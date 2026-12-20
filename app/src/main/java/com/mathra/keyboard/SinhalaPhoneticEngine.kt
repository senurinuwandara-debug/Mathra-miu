package com.mathra.keyboard

/**
 * On-device rule-based Sinhala phonetic (Singlish) to Sinhala Unicode engine.
 * Converts Romanized Sinhala words like "kohomada" -> "කොහොමද", "sri" -> "ශ්‍රී",
 * and supports direct consonant + vowel/conjunct combinations.
 * Zero network calls, zero persistence.
 */
object SinhalaPhoneticEngine {

    private const val HAL = "\u0DCA" // ්
    private const val ZWJ = "\u200D" // Zero-width joiner for yansaya / rakaransaya

    // Common whole-word phonetic mappings for effortless everyday Sri Lankan typing
    private val exactWordMap: Map<String, String> = mapOf(
        "sri" to "ශ්‍රී",
        "shri" to "ශ්‍රී",
        "sinhala" to "සිංහල",
        "sinhal" to "සිංහල",
        "lanka" to "ලංකා",
        "ayubowan" to "ආයුබෝවන්",
        "aayubowan" to "ආයුබෝවන්",
        "kohomada" to "කොහොමද",
        "kohoma" to "කොහොම",
        "koheda" to "කොහේද",
        "sthoothiyi" to "ස්තූතියි",
        "sthoothi" to "ස්තූති",
        "sthuthi" to "ස්තුති",
        "sthuthiyi" to "ස්තුතියි",
        "stuti" to "ස්තුති",
        "oyata" to "ඔයාට",
        "oya" to "ඔයා",
        "oba" to "ඔබ",
        "obata" to "ඔබට",
        "mama" to "මම",
        "mata" to "මට",
        "mage" to "මගේ",
        "ape" to "අපේ",
        "api" to "අපි",
        "apita" to "අපිට",
        "honda" to "හොඳ",
        "hondai" to "හොඳයි",
        "hodai" to "හොඳයි",
        "narakai" to "නරකයි",
        "eka" to "ඒක",
        "ekak" to "එකක්",
        "ow" to "ඔව්",
        "naa" to "නෑ",
        "naha" to "නැහැ",
        "nehe" to "නැහැ",
        "epaa" to "එපා",
        "epa" to "එපා",
        "wada" to "වැඩ",
        "wedak" to "වැඩක්",
        "yanna" to "යන්න",
        "enna" to "එන්න",
        "giya" to "ගියා",
        "awa" to "ආවා",
        "kanna" to "කන්න",
        "bonna" to "බොන්න",
        "balanna" to "බලන්න",
        "katha" to "කතා",
        "karanna" to "කරන්න",
        "innawa" to "ඉන්නවා",
        "inna" to "ඉන්න",
        "ganna" to "ගන්න",
        "danna" to "දන්න",
        "dannawa" to "දන්නවා",
        "puluwan" to "පුළුවන්",
        "ba" to "බෑ",
        "bae" to "බෑ",
        "hari" to "හරි",
        "lasanai" to "ලස්සනයි",
        "lassanai" to "ලස්සනයි",
        "lassana" to "ලස්සන",
        "sathutui" to "සතුටුයි",
        "sathuta" to "සතුට",
        "adarei" to "ආදරෙයි",
        "adare" to "ආදරේ",
        "yaaluwa" to "යාළුවා",
        "yaluwa" to "යාළුවා",
        "yaaluwane" to "යාළුවනේ",
        "nangi" to "නංගි",
        "malli" to "මල්ලි",
        "aiya" to "අයියා",
        "akka" to "අක්කා",
        "amma" to "අම්මා",
        "thaththa" to "තාත්තා",
        "tata" to "තාත්තා",
        "gedara" to "ගෙදර",
        "potha" to "පොත",
        "colombo" to "කොළඹ",
        "kolamba" to "කොළඹ",
        "kandy" to "මහනුවර",
        "mahanuwara" to "මහනුවර",
        "galle" to "ගාල්ල",
        "gaalla" to "ගාල්ල",
        "mathra" to "මත්‍රා",
        "subha" to "සුභ",
        "suba" to "සුභ",
        "udasanak" to "උදෑසනක්",
        "rathriyak" to "රාත්‍රියක්",
        "dawasaki" to "දවසක්"
    )

    // Ordered longest-first for greedy matching
    private val independentVowels: List<Pair<String, String>> = listOf(
        "aae" to "ඈ",
        "aai" to "ඓ",
        "aa" to "ආ",
        "ae" to "ඇ",
        "ii" to "ඊ",
        "ee" to "ඒ",
        "uu" to "ඌ",
        "oo" to "ඕ",
        "ai" to "ඓ",
        "au" to "ඖ",
        "AE" to "ඈ",
        "AA" to "ආ",
        "A" to "ආ",
        "E" to "ඒ",
        "I" to "ඊ",
        "O" to "ඕ",
        "U" to "ඌ",
        "a" to "අ",
        "e" to "එ",
        "i" to "ඉ",
        "o" to "ඔ",
        "u" to "උ"
    )

    private val vowelSigns: List<Pair<String, String>> = listOf(
        "aae" to "ෑ",
        "ruu" to "ෲ",
        "aa" to "ා",
        "ae" to "ැ",
        "ii" to "ී",
        "ee" to "ේ",
        "uu" to "ූ",
        "oo" to "ෝ",
        "ai" to "ෛ",
        "au" to "ෞ",
        "ru" to "ෘ",
        "A" to "ා",
        "E" to "ේ",
        "I" to "ී",
        "O" to "ෝ",
        "U" to "ූ",
        "a" to "",   // inherent vowel removes hal kirima
        "e" to "ෙ",
        "i" to "ි",
        "o" to "ො",
        "u" to "ු"
    )

    private val consonants: List<Pair<String, String>> = listOf(
        "chh" to "ඡ",
        "nnd" to "ඳ",
        "nng" to "ඟ",
        "thh" to "ථ",
        "dhh" to "ධ",
        "kh" to "ඛ",
        "gh" to "ඝ",
        "ch" to "ච",
        "Ch" to "ඡ",
        "jh" to "ඣ",
        "Th" to "ඨ",
        "Dh" to "ඪ",
        "th" to "ත",
        "dh" to "ද",
        "ph" to "ඵ",
        "bh" to "භ",
        "sh" to "ශ",
        "Sh" to "ෂ",
        "gn" to "ඥ",
        "GN" to "ඥ",
        "ng" to "ං",
        "k" to "ක",
        "g" to "ග",
        "c" to "ච",
        "j" to "ජ",
        "T" to "ට",
        "D" to "ඩ",
        "N" to "ණ",
        "t" to "ත",
        "d" to "ද",
        "n" to "න",
        "p" to "ප",
        "b" to "බ",
        "m" to "ම",
        "y" to "ය",
        "r" to "ර",
        "l" to "ල",
        "L" to "ළ",
        "v" to "ව",
        "w" to "ව",
        "s" to "ස",
        "S" to "ෂ",
        "h" to "හ",
        "f" to "ෆ",
        "H" to "ඃ",
        "x" to "ං"
    )

    private val vowelSignChars: Set<Char> = setOf(
        '\u0DCA', '\u0DCF', '\u0DD0', '\u0DD1', '\u0DD2', '\u0DD3',
        '\u0DD4', '\u0DD6', '\u0DD8', '\u0DD9', '\u0DDA', '\u0DDB',
        '\u0DDC', '\u0DDD', '\u0DDE', '\u0DDF', '\u0DF2', '\u0DF3'
    )

    private val sinhalaConsonantRange = '\u0D9A'..'\u0DC6'

    /**
     * Transliterates a Romanized Sinhala (Singlish) word into Sinhala Unicode.
     */
    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val lower = input.lowercase()
        exactWordMap[lower]?.let { return it }

        val out = StringBuilder()
        var i = 0
        val len = input.length

        while (i < len) {
            // Check special "ng" followed by vowel -> "ඟ" vs word-end/consonant -> "ං"
            if (input.startsWith("ng", i, ignoreCase = true)) {
                val nextIdx = i + 2
                if (nextIdx >= len || matchPrefix(input, nextIdx, vowelSigns) == null) {
                    out.append("ං")
                    i += 2
                    continue
                } else {
                    out.append("ඟ")
                    i += 2
                    val vMatch = matchPrefix(input, i, vowelSigns)
                    if (vMatch != null) {
                        out.append(vMatch.second)
                        i += vMatch.first.length
                    } else {
                        out.append(HAL)
                    }
                    continue
                }
            }

            // Try consonant first
            val cMatch = matchPrefix(input, i, consonants)
            if (cMatch != null) {
                out.append(cMatch.second)
                i += cMatch.first.length

                // Check for rakaransaya (C + r) or yansaya (C + y) before a vowel
                val isConjunctLead = cMatch.second != "ං" && cMatch.second != "ඃ" &&
                    cMatch.second != "ර" && cMatch.second != "ය"
                if (isConjunctLead && i < len) {
                    val ch = input[i]
                    if ((ch == 'r' || ch == 'R') && (i + 1 < len && matchPrefix(input, i + 1, vowelSigns) != null)) {
                        out.append(HAL).append(ZWJ).append("ර")
                        i += 1
                    } else if (ch == 'y' && (i + 1 < len && matchPrefix(input, i + 1, vowelSigns) != null)) {
                        out.append(HAL).append(ZWJ).append("ය")
                        i += 1
                    }
                }

                // Now check attached vowel sign
                val vMatch = matchPrefix(input, i, vowelSigns)
                if (vMatch != null) {
                    out.append(vMatch.second)
                    i += vMatch.first.length
                } else if (cMatch.second != "ං" && cMatch.second != "ඃ") {
                    out.append(HAL)
                }
                continue
            }

            // Try independent vowel
            val ivMatch = matchPrefix(input, i, independentVowels)
            if (ivMatch != null) {
                out.append(ivMatch.second)
                i += ivMatch.first.length
                continue
            }

            // Fallback: preserve digits, symbols, or punctuation unchanged
            out.append(input[i])
            i += 1
        }

        return out.toString()
    }

    /**
     * Combines an existing Sinhala character before the cursor with a modifier pillam or conjunct
     * (used for smart direct Sinhala keyboard combinations like yansaya and rakaransaya).
     */
    fun combineSequence(beforeCursor: CharSequence?, incoming: String): String {
        if (beforeCursor.isNullOrEmpty()) return incoming
        val lastChar = beforeCursor.last()

        // If user taps yansaya/rakaransaya helper after a bare consonant, insert cleanly.
        if (incoming == YANSAYA_TOKEN) {
            return when {
                lastChar == '\u0DCA' -> ZWJ + "ය"
                lastChar in sinhalaConsonantRange -> HAL + ZWJ + "ය"
                else -> "ය"
            }
        }
        if (incoming == RAKARANSAYA_TOKEN) {
            return when {
                lastChar == '\u0DCA' -> ZWJ + "ර"
                lastChar in sinhalaConsonantRange -> HAL + ZWJ + "ර"
                else -> "ර"
            }
        }
        // Prevent duplicate consecutive vowel signs of the exact same codepoint.
        if (incoming.length == 1 && incoming[0] in vowelSignChars && lastChar == incoming[0]) {
            return ""
        }
        return incoming
    }

    fun isSinhalaConsonant(ch: Char): Boolean = ch in sinhalaConsonantRange

    private fun matchPrefix(
        text: String,
        start: Int,
        table: List<Pair<String, String>>
    ): Pair<String, String>? {
        for (entry in table) {
            if (text.startsWith(entry.first, startIndex = start, ignoreCase = false)) {
                return entry
            }
        }
        // Second pass case-insensitive for convenience (except T/D/N/L/S distinction handled above)
        for (entry in table) {
            if (entry.first.length > 1 && text.startsWith(entry.first, startIndex = start, ignoreCase = true)) {
                return entry
            }
        }
        return null
    }

    const val YANSAYA_TOKEN = "__MATHRA_YANSAYA__"
    const val RAKARANSAYA_TOKEN = "__MATHRA_RAKARANSAYA__"
}

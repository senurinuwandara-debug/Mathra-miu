package com.mathra.keyboard

import kotlin.math.abs

data class SuggestionResult(
    val suggestions: List<String> = emptyList(),
    val autoCorrectWord: String? = null,
    val shortcutExpansion: String? = null,
    val emojiSuggestions: List<String> = emptyList()
)

/**
 * Pure on-device suggestion and basic autocorrection engine for English and Sinhala.
 * Uses compact bundled dictionaries ordered by everyday frequency.
 * Zero network calls, zero learning/storage of user text.
 */
object SmartSuggestionEngine {

    private val englishDictionary: List<String> = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
        "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
        "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
        "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
        "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
        "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
        "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
        "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
        "hello", "hey", "hi", "thanks", "thank", "please", "sorry", "great", "awesome", "nice",
        "morning", "afternoon", "evening", "night", "today", "tomorrow", "yesterday", "week", "month", "happy",
        "birthday", "love", "friend", "family", "home", "school", "office", "phone", "message", "call",
        "meeting", "ready", "coming", "going", "eating", "coffee", "tea", "water", "food", "help",
        "yes", "yeah", "okay", "sure", "maybe", "always", "never", "very", "much", "more",
        "really", "right", "left", "here", "where", "why", "feel", "better", "best", "fine",
        "weather", "sunny", "rain", "music", "movie", "book", "game", "photo", "video", "share",
        "send", "reply", "soon", "later", "wait", "done", "start", "stop", "open", "close",
        "keyboard", "typing", "smart", "fast", "clean", "theme", "teddy", "mathra", "english", "sinhala",
        "welcome", "amazing", "beautiful", "lovely", "enjoy", "smile", "peace", "dream", "hope", "kind",
        "Sri", "Lanka", "Colombo", "Kandy", "Galle", "receive", "believe", "address", "calendar", "check"
    )

    private val englishDictionaryLower: Map<String, String> =
        englishDictionary.associateBy { it.lowercase() }

    private val commonEnglishTypos: Map<String, String> = mapOf(
        "teh" to "the",
        "hte" to "the",
        "adn" to "and",
        "nad" to "and",
        "waht" to "what",
        "whta" to "what",
        "thsi" to "this",
        "tihs" to "this",
        "taht" to "that",
        "wiht" to "with",
        "whihc" to "which",
        "yuo" to "you",
        "yuor" to "your",
        "helo" to "hello",
        "hllo" to "hello",
        "thnaks" to "thanks",
        "thaanks" to "thanks",
        "thanx" to "thanks",
        "pleae" to "please",
        "plase" to "please",
        "pls" to "please",
        "sory" to "sorry",
        "becuase" to "because",
        "beacuse" to "because",
        "recieve" to "receive",
        "beleive" to "believe",
        "freind" to "friend",
        "frend" to "friend",
        "tomorow" to "tomorrow",
        "tmrw" to "tomorrow",
        "mornign" to "morning",
        "godo" to "good",
        "dont" to "don't",
        "cant" to "can't",
        "wont" to "won't",
        "didnt" to "didn't",
        "isnt" to "isn't",
        "im" to "I'm",
        "ive" to "I've",
        "youre" to "you're",
        "thats" to "that's",
        "hav" to "have",
        "hvae" to "have",
        "knwo" to "know",
        "konw" to "know",
        "wrok" to "work",
        "gret" to "great",
        "gerat" to "great",
        "langauge" to "language",
        "keybaord" to "keyboard",
        "keybord" to "keyboard"
    )

    // Everyday Sinhala Unicode words & Singlish stems for phonetic autocomplete
    private val sinhalaWords: List<String> = listOf(
        "ආයුබෝවන්", "කොහොමද", "ඔයාට", "මම", "ඔයා", "ඔබ", "ඔබට", "මට", "මගේ", "අපේ",
        "අපි", "හොඳයි", "හොඳ", "ස්තූතියි", "ස්තුති", "සිංහල", "ලංකා", "ශ්‍රී", "ලස්සනයි", "ලස්සන",
        "සතුටුයි", "සතුට", "ආදරෙයි", "ආදරේ", "යාළුවා", "යාළුවනේ", "අම්මා", "තාත්තා", "අයියා", "අක්කා",
        "නංගි", "මල්ලි", "ගෙදර", "පාසල", "කාර්යාලය", "වැඩ", "පොත", "කෑම", "වතුර", "තේ",
        "කෝපි", "ඔව්", "නැහැ", "නෑ", "එපා", "හරි", "පුළුවන්", "බෑ", "එන්න", "යන්න",
        "ගියා", "ආවා", "කන්න", "බොන්න", "බලන්න", "කතා", "කරන්න", "ඉන්නවා", "ඉන්න", "ගන්න",
        "දන්නවා", "දන්න", "කොහේද", "කොහොම", "මොකද", "මොනවද", "කවදාද", "ඇයි", "දැන්", "අද",
        "හෙට", "ඊයේ", "උදෑසනක්", "රාත්‍රියක්", "දවසක්", "සුභ", "සාදරයෙන්", "පිළිගනිමු", "සමාවෙන්න", "කරුණාකර",
        "කොළඹ", "මහනුවර", "ගාල්ල", "මාතර", "යාපනය", "කළුතර", "ගම්පහ", "කුරුණෑගල", "රත්නපුර", "බදුල්ල",
        "මත්‍රා", "දුරකථනය", "පණිවිඩය", "වෙලාව", "සිහිනය", "සාමය", "සිනහව", "මිතුරා", "පවුල", "රට"
    )

    private val singlishStems: List<Pair<String, String>> = listOf(
        "ayubowan" to "ආයුබෝවන්",
        "kohomada" to "කොහොමද",
        "kohoma" to "කොහොම",
        "koheda" to "කොහේද",
        "sthoothiyi" to "ස්තූතියි",
        "sthuthi" to "ස්තුති",
        "sinhala" to "සිංහල",
        "lanka" to "ලංකා",
        "sri" to "ශ්‍රී",
        "oyata" to "ඔයාට",
        "obata" to "ඔබට",
        "mama" to "මම",
        "mage" to "මගේ",
        "mata" to "මට",
        "hondai" to "හොඳයි",
        "honda" to "හොඳ",
        "lassanai" to "ලස්සනයි",
        "sathutui" to "සතුටුයි",
        "adarei" to "ආදරෙයි",
        "yaaluwa" to "යාළුවා",
        "yanna" to "යන්න",
        "enna" to "එන්න",
        "kanna" to "කන්න",
        "bonna" to "බොන්න",
        "balanna" to "බලන්න",
        "karanna" to "කරන්න",
        "innawa" to "ඉන්නවා",
        "dannawa" to "දන්නවා",
        "puluwan" to "පුළුවන්",
        "gedara" to "ගෙදර",
        "amma" to "අම්මා",
        "thaththa" to "තාත්තා",
        "colombo" to "කොළඹ",
        "mahanuwara" to "මහනුවර",
        "mathra" to "මත්‍රා",
        "subha" to "සුභ"
    )

    private val nextWordEnglish: Map<String, List<String>> = mapOf(
        "hello" to listOf("there", "friend", "everyone"),
        "hi" to listOf("there", "how", "friend"),
        "good" to listOf("morning", "night", "afternoon"),
        "thank" to listOf("you", "god", "you!"),
        "how" to listOf("are", "is", "about"),
        "i" to listOf("am", "have", "love"),
        "are" to listOf("you", "we", "they"),
        "see" to listOf("you", "it", "later"),
        "sri" to listOf("Lanka", "Lankan"),
        "happy" to listOf("birthday", "day", "weekend")
    )

    private val nextWordSinhala: Map<String, List<String>> = mapOf(
        "සුභ" to listOf("උදෑසනක්", "රාත්‍රියක්", "දවසක්"),
        "ශ්‍රී" to listOf("ලංකා", "ලංකාව"),
        "ඔයාට" to listOf("කොහොමද", "ස්තූතියි", "ආදරෙයි"),
        "මම" to listOf("හොඳින්", "ගෙදර", "එන්නම්"),
        "ඔබට" to listOf("ස්තූතියි", "සුභ", "කොහොමද"),
        "කොහොමද" to listOf("ඔයාට", "ඉන්නේ", "වැඩ")
    )

    fun suggest(
        language: KeyboardLanguage,
        composingWord: String,
        previousWord: String,
        suggestionsEnabled: Boolean,
        autocorrectEnabled: Boolean,
        personalDictionary: List<String> = emptyList(),
        wordFrequency: Map<String, Int> = emptyMap(),
        shortcuts: List<TextShortcut> = emptyList()
    ): SuggestionResult {
        if (!suggestionsEnabled && !autocorrectEnabled) return SuggestionResult()

        // Exact shortcut match (e.g. "omw" -> "On my way!", "ayb" -> "ආයුබෝවන්! 🙏")
        val trimmedTrigger = composingWord.trim().lowercase()
        val matchedShortcut = if (trimmedTrigger.isNotEmpty()) {
            shortcuts.firstOrNull { it.trigger.equals(trimmedTrigger, ignoreCase = true) }
        } else {
            null
        }
        val emojiHints = if (suggestionsEnabled && composingWord.length >= 2) {
            EmojiCatalog.suggestForWord(composingWord)
        } else {
            emptyList()
        }

        val base = when (language) {
            KeyboardLanguage.ENGLISH -> suggestEnglish(
                word = composingWord,
                prevWord = previousWord,
                suggestionsEnabled = suggestionsEnabled,
                autocorrectEnabled = autocorrectEnabled,
                personalDictionary = personalDictionary,
                wordFrequency = wordFrequency
            )
            KeyboardLanguage.SINHALA -> suggestSinhalaUnicode(
                word = composingWord,
                prevWord = previousWord,
                suggestionsEnabled = suggestionsEnabled,
                personalDictionary = personalDictionary,
                wordFrequency = wordFrequency
            )
            KeyboardLanguage.SINHALA_PHONETIC -> suggestSinhalaPhonetic(
                romanized = composingWord,
                suggestionsEnabled = suggestionsEnabled,
                personalDictionary = personalDictionary
            )
        }

        if (matchedShortcut != null && suggestionsEnabled) {
            val merged = (listOf(matchedShortcut.expansion) + base.suggestions)
                .distinct()
                .take(3)
            return base.copy(
                suggestions = merged,
                shortcutExpansion = matchedShortcut.expansion,
                emojiSuggestions = emojiHints
            )
        }

        return base.copy(emojiSuggestions = emojiHints)
    }

    private fun suggestEnglish(
        word: String,
        prevWord: String,
        suggestionsEnabled: Boolean,
        autocorrectEnabled: Boolean,
        personalDictionary: List<String>,
        wordFrequency: Map<String, Int>
    ): SuggestionResult {
        if (word.isEmpty()) {
            if (!suggestionsEnabled) return SuggestionResult()
            val next = nextWordEnglish[prevWord.lowercase()]
                ?: wordFrequency.entries
                    .filter { it.key.all { ch -> ch.isLetter() && ch.code < 128 } }
                    .sortedByDescending { it.value }
                    .map { it.key }
                    .take(3)
                    .ifEmpty { listOf("Hello", "Thanks", "Good") }
            return SuggestionResult(suggestions = next.take(3))
        }

        val lower = word.lowercase()
        val personalLower = personalDictionary.associateBy { it.lowercase() }
        val typoFix = commonEnglishTypos[lower]
        val isExactMatch = englishDictionaryLower.containsKey(lower) || personalLower.containsKey(lower)

        val autoCorrect: String? = when {
            !autocorrectEnabled -> null
            typoFix != null -> matchCase(word, typoFix)
            !isExactMatch && lower.length >= 3 -> findFuzzyMatch(lower)?.let { matchCase(word, it) }
            else -> null
        }

        if (!suggestionsEnabled) {
            return SuggestionResult(suggestions = emptyList(), autoCorrectWord = autoCorrect)
        }

        val ranked = LinkedHashSet<String>()
        if (autoCorrect != null) ranked.add(autoCorrect)

        // Personal dictionary prefix matches first
        personalDictionary
            .filter { it.lowercase().startsWith(lower) && it.lowercase() != lower }
            .sortedByDescending { wordFrequency[it.lowercase()] ?: 0 }
            .take(3)
            .forEach { ranked.add(it) }

        // Combined dictionary sorted by local frequency boost
        englishDictionary
            .asSequence()
            .filter { it.lowercase().startsWith(lower) && it.lowercase() != lower }
            .sortedByDescending { wordFrequency[it.lowercase()] ?: 0 }
            .take(4)
            .forEach { ranked.add(matchCase(word, it)) }

        if (ranked.size < 3 && isExactMatch) {
            (personalLower[lower] ?: englishDictionaryLower[lower])?.let {
                ranked.add(matchCase(word, it))
            }
        }

        return SuggestionResult(
            suggestions = ranked.take(3),
            autoCorrectWord = autoCorrect
        )
    }

    private fun suggestSinhalaUnicode(
        word: String,
        prevWord: String,
        suggestionsEnabled: Boolean,
        personalDictionary: List<String>,
        wordFrequency: Map<String, Int>
    ): SuggestionResult {
        if (!suggestionsEnabled) return SuggestionResult()
        if (word.isEmpty()) {
            val next = nextWordSinhala[prevWord] ?: listOf("ආයුබෝවන්", "කොහොමද", "ස්තූතියි")
            return SuggestionResult(suggestions = next.take(3))
        }
        val matches = (personalDictionary + sinhalaWords)
            .distinct()
            .filter { it.startsWith(word) }
            .sortedByDescending { wordFrequency[it.lowercase()] ?: 0 }
            .take(3)
        return SuggestionResult(suggestions = matches)
    }

    private fun suggestSinhalaPhonetic(
        romanized: String,
        suggestionsEnabled: Boolean,
        personalDictionary: List<String>
    ): SuggestionResult {
        if (!suggestionsEnabled) return SuggestionResult()
        if (romanized.isEmpty()) {
            return SuggestionResult(suggestions = listOf("ආයුබෝවන්", "කොහොමද", "ස්තූතියි"))
        }

        val lower = romanized.lowercase()
        val liveConverted = SinhalaPhoneticEngine.transliterate(romanized)
        val ranked = LinkedHashSet<String>()
        if (liveConverted.isNotBlank()) ranked.add(liveConverted)

        singlishStems
            .filter { it.first.startsWith(lower) }
            .forEach { ranked.add(it.second) }

        if (ranked.size < 3 && liveConverted.isNotEmpty()) {
            (personalDictionary + sinhalaWords)
                .distinct()
                .filter { it.startsWith(liveConverted) }
                .forEach { ranked.add(it) }
        }

        return SuggestionResult(
            suggestions = ranked.take(3),
            autoCorrectWord = null
        )
    }

    private fun findFuzzyMatch(lower: String): String? {
        // Basic edit-distance-1 check for short/common typos (transposition, omission, 1 substitution)
        for (candidate in englishDictionary) {
            val cLower = candidate.lowercase()
            if (abs(cLower.length - lower.length) > 1) continue
            if (isEditDistanceOneOrTransposition(lower, cLower)) {
                return candidate
            }
        }
        return null
    }

    private fun isEditDistanceOneOrTransposition(a: String, b: String): Boolean {
        if (a == b) return false
        if (a.length == b.length) {
            val diffs = mutableListOf<Int>()
            for (i in a.indices) {
                if (a[i] != b[i]) diffs.add(i)
                if (diffs.size > 2) return false
            }
            if (diffs.size == 1) return true
            if (diffs.size == 2 && diffs[1] == diffs[0] + 1) {
                return a[diffs[0]] == b[diffs[1]] && a[diffs[1]] == b[diffs[0]]
            }
            return false
        }
        val shorter = if (a.length < b.length) a else b
        val longer = if (a.length < b.length) b else a
        var si = 0
        var li = 0
        var skipped = false
        while (si < shorter.length && li < longer.length) {
            if (shorter[si] == longer[li]) {
                si++
                li++
            } else {
                if (skipped) return false
                skipped = true
                li++
            }
        }
        return true
    }

    private fun matchCase(source: String, target: String): String {
        if (target.contains('\'')) return target
        return when {
            source.length > 1 && source.all { it.isUpperCase() } -> target.uppercase()
            source.firstOrNull()?.isUpperCase() == true ->
                target.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            else -> target
        }
    }
}

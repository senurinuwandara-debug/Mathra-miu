package com.mathra.keyboard

/**
 * High-precision Unicode Stylish Text & Sinhala Decoration Engine.
 *
 * Important integrity guarantees:
 * - Uses genuine Unicode substitution only (never claims font installation).
 * - Never alters, splits, or corrupts Sinhala Unicode code points (\u0D80..\u0DFF),
 *   ZWJ (\u200D), ZWNJ (\u200C), or combining marks inside Sinhala clusters.
 * - For Sinhala input, applies safe decorative wrappers, frames, and word separators.
 * - Leaves any unsupported characters untouched rather than emitting broken tofu glyphs.
 */
enum class StylishCategory(val label: String) {
    ALL("All"),
    UNICODE("Unicode"),
    SINHALA("Sinhala"),
    FRAMED("Framed"),
    NUMBERS("Numbers"),
    CUTE("Cute"),
    GAMING("Gaming"),
    LUXURY("Luxury")
}

data class StylishPreset(
    val id: String,
    val name: String,
    val category: StylishCategory,
    val description: String,
    val supportsLiveTyping: Boolean = false,
    val sinhalaSafe: Boolean = true,
    val transform: (String) -> String
) {
    fun preview(sample: String): String {
        val text = sample.ifBlank {
            if (category == StylishCategory.SINHALA) "ආයුබෝවන්" else "Mathra"
        }
        return transform(text)
    }
}

object StylishTextEngine {

    const val STYLE_PLAIN_ID = "plain"

    private const val SINHALA_START = 0x0D80
    private const val SINHALA_END = 0x0DFF
    private const val ZWJ = 0x200D
    private const val ZWNJ = 0x200C

    fun containsSinhala(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            if (cp in SINHALA_START..SINHALA_END) return true
            i += Character.charCount(cp)
        }
        return false
    }

    private fun isSinhalaChar(cp: Int): Boolean =
        cp in SINHALA_START..SINHALA_END || cp == ZWJ || cp == ZWNJ

    /**
     * Maps ASCII letters (and optionally digits) via a code-point mapper while
     * strictly leaving Sinhala characters, emojis, and unsupported symbols untouched.
     */
    private fun mapAscii(
        input: String,
        upper: (Char) -> Int?,
        lower: (Char) -> Int?,
        digit: ((Char) -> Int?)? = null
    ): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            i += Character.charCount(cp)
            if (isSinhalaChar(cp) || cp > 127) {
                sb.appendCodePoint(cp)
                continue
            }
            val ch = cp.toChar()
            val mapped = when {
                ch in 'A'..'Z' -> upper(ch)
                ch in 'a'..'z' -> lower(ch)
                digit != null && ch in '0'..'9' -> digit(ch)
                else -> null
            }
            if (mapped != null) {
                sb.appendCodePoint(mapped)
            } else {
                sb.appendCodePoint(cp)
            }
        }
        return sb.toString()
    }

    private fun mapAsciiString(
        input: String,
        table: Map<Char, String>
    ): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            i += Character.charCount(cp)
            if (isSinhalaChar(cp) || cp > 127) {
                sb.appendCodePoint(cp)
                continue
            }
            val ch = cp.toChar()
            sb.append(table[ch] ?: ch)
        }
        return sb.toString()
    }

    /**
     * Adds a combining mark ONLY after safe Latin letters/digits — NEVER after Sinhala
     * characters, ZWJ, ZWNJ, or existing combining marks.
     */
    private fun addCombiningLatinOnly(input: String, mark: String): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            i += Character.charCount(cp)
            sb.appendCodePoint(cp)
            if (cp in 'A'.code..'Z'.code || cp in 'a'.code..'z'.code || cp in '0'.code..'9'.code) {
                sb.append(mark)
            }
        }
        return sb.toString()
    }

    private fun decorateSpaces(input: String, separator: String): String {
        if (input.isBlank()) return input
        return input.trim().split(Regex("\\s+")).joinToString(separator)
    }

    private fun wrap(input: String, prefix: String, suffix: String): String {
        if (input.isEmpty()) return ""
        return "$prefix$input$suffix"
    }

    // ---- Unicode Mathematical Code-Point Tables ----

    private fun boldSerif(text: String) = mapAscii(
        text,
        upper = { 0x1D400 + (it - 'A') },
        lower = { 0x1D41A + (it - 'a') },
        digit = { 0x1D7CE + (it - '0') }
    )

    private fun italicSerif(text: String) = mapAscii(
        text,
        upper = { 0x1D434 + (it - 'A') },
        lower = { if (it == 'h') 0x210E else 0x1D44E + (it - 'a') }
    )

    private fun boldItalicSerif(text: String) = mapAscii(
        text,
        upper = { 0x1D468 + (it - 'A') },
        lower = { 0x1D482 + (it - 'a') }
    )

    private fun boldSans(text: String) = mapAscii(
        text,
        upper = { 0x1D5D4 + (it - 'A') },
        lower = { 0x1D5EE + (it - 'a') },
        digit = { 0x1D7EC + (it - '0') }
    )

    private fun italicSans(text: String) = mapAscii(
        text,
        upper = { 0x1D608 + (it - 'A') },
        lower = { 0x1D622 + (it - 'a') }
    )

    private fun boldItalicSans(text: String) = mapAscii(
        text,
        upper = { 0x1D63C + (it - 'A') },
        lower = { 0x1D656 + (it - 'a') }
    )

    private fun script(text: String) = mapAscii(
        text,
        upper = {
            when (it) {
                'B' -> 0x212C
                'E' -> 0x2130
                'F' -> 0x2131
                'H' -> 0x210B
                'I' -> 0x2110
                'L' -> 0x2112
                'M' -> 0x2133
                'R' -> 0x211B
                else -> 0x1D49C + (it - 'A')
            }
        },
        lower = {
            when (it) {
                'e' -> 0x212F
                'g' -> 0x210A
                'o' -> 0x2134
                else -> 0x1D4B6 + (it - 'a')
            }
        }
    )

    private fun boldScript(text: String) = mapAscii(
        text,
        upper = { 0x1D4D0 + (it - 'A') },
        lower = { 0x1D4EA + (it - 'a') }
    )

    private fun fraktur(text: String) = mapAscii(
        text,
        upper = {
            when (it) {
                'C' -> 0x212D
                'H' -> 0x210C
                'I' -> 0x2111
                'R' -> 0x211C
                'Z' -> 0x2128
                else -> 0x1D504 + (it - 'A')
            }
        },
        lower = { 0x1D51E + (it - 'a') }
    )

    private fun boldFraktur(text: String) = mapAscii(
        text,
        upper = { 0x1D56C + (it - 'A') },
        lower = { 0x1D586 + (it - 'a') }
    )

    private fun doubleStruck(text: String) = mapAscii(
        text,
        upper = {
            when (it) {
                'C' -> 0x2102
                'H' -> 0x210D
                'N' -> 0x2115
                'P' -> 0x2119
                'Q' -> 0x211A
                'R' -> 0x211D
                'Z' -> 0x2124
                else -> 0x1D538 + (it - 'A')
            }
        },
        lower = { 0x1D552 + (it - 'a') },
        digit = { 0x1D7D8 + (it - '0') }
    )

    private fun monospace(text: String) = mapAscii(
        text,
        upper = { 0x1D670 + (it - 'A') },
        lower = { 0x1D68A + (it - 'a') },
        digit = { 0x1D7F6 + (it - '0') }
    )

    private fun sansRegular(text: String) = mapAscii(
        text,
        upper = { 0x1D5A0 + (it - 'A') },
        lower = { 0x1D5BA + (it - 'a') },
        digit = { 0x1D7E2 + (it - '0') }
    )

    private fun circled(text: String) = mapAscii(
        text,
        upper = { 0x24B6 + (it - 'A') },
        lower = { 0x24D0 + (it - 'a') },
        digit = { if (it == '0') 0x24EA else 0x2460 + (it - '1') }
    )

    private fun filledCircled(text: String) = mapAscii(
        text,
        upper = { 0x1F150 + (it - 'A') },
        lower = { 0x1F150 + (it - 'a') },
        digit = { if (it == '0') 0x24FF else 0x2776 + (it - '1') }
    )

    private fun squared(text: String) = mapAscii(
        text,
        upper = { 0x1F130 + (it - 'A') },
        lower = { 0x1F130 + (it - 'a') }
    )

    private fun negativeSquared(text: String) = mapAscii(
        text,
        upper = { 0x1F170 + (it - 'A') },
        lower = { 0x1F170 + (it - 'a') }
    )

    private fun parenthesized(text: String) = mapAscii(
        text,
        upper = { 0x1F110 + (it - 'A') },
        lower = { 0x249C + (it - 'a') },
        digit = { if (it == '0') null else 0x2474 + (it - '1') }
    )

    private fun fullwidth(text: String) = mapAscii(
        text,
        upper = { 0xFF21 + (it - 'A') },
        lower = { 0xFF41 + (it - 'a') },
        digit = { 0xFF10 + (it - '0') }
    )

    private val SMALL_CAPS_MAP: Map<Char, String> = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ",
        'f' to "ғ", 'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ",
        'k' to "ᴋ", 'l' to "ʟ", 'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ",
        'p' to "ᴘ", 'r' to "ʀ", 's' to "s", 't' to "ᴛ", 'u' to "ᴜ",
        'v' to "ᴠ", 'w' to "ᴡ", 'y' to "ʏ", 'z' to "ᴢ"
    )

    private fun smallCaps(text: String) = mapAsciiString(text, SMALL_CAPS_MAP)

    private val SUPERSCRIPT_MAP: Map<Char, String> = mapOf(
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹",
        '+' to "⁺", '-' to "⁻", '=' to "⁼", '(' to "⁽", ')' to "⁾",
        'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ",
        'f' to "ᶠ", 'g' to "ᵍ", 'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ",
        'k' to "ᵏ", 'l' to "ˡ", 'm' to "ᵐ", 'n' to "ⁿ", 'o' to "ᵒ",
        'p' to "ᵖ", 'r' to "ʳ", 's' to "ˢ", 't' to "ᵗ", 'u' to "ᵘ",
        'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ", 'y' to "ʸ", 'z' to "ᶻ"
    )

    private fun superscript(text: String) = mapAsciiString(text, SUPERSCRIPT_MAP)

    private val SUBSCRIPT_MAP: Map<Char, String> = mapOf(
        '0' to "₀", '1' to "₁", '2' to "₂", '3' to "₃", '4' to "₄",
        '5' to "₅", '6' to "₆", '7' to "₇", '8' to "₈", '9' to "₉",
        '+' to "₊", '-' to "₋", '=' to "₌", '(' to "₍", ')' to "₎",
        'a' to "ₐ", 'e' to "ₑ", 'h' to "ₕ", 'i' to "ᵢ", 'j' to "ⱼ",
        'k' to "ₖ", 'l' to "ₗ", 'm' to "ₘ", 'n' to "ₙ", 'o' to "ₒ",
        'p' to "ₚ", 'r' to "ᵣ", 's' to "ₛ", 't' to "ₜ", 'u' to "ᵤ",
        'v' to "ᵥ", 'x' to "ₓ"
    )

    private fun subscript(text: String) = mapAsciiString(text, SUBSCRIPT_MAP)

    private val DOUBLE_STRUCK_DIGITS = arrayOf("𝟘", "𝟙", "𝟚", "𝟛", "𝟜", "𝟝", "𝟞", "𝟟", "𝟠", "𝟡")
    private val KEYCAP_DIGITS = arrayOf("0️⃣", "1️⃣", "2️⃣", "3️⃣", "4️⃣", "5️⃣", "6️⃣", "7️⃣", "8️⃣", "9️⃣")
    private val DOT_NUMBERS = arrayOf("🄀", "⒈", "⒉", "⒊", "⒋", "⒌", "⒍", "⒎", "⒏", "⒐")
    private val ROMAN_DIGITS = arrayOf("0", "Ⅰ", "Ⅱ", "Ⅲ", "Ⅳ", "Ⅴ", "Ⅵ", "Ⅶ", "Ⅷ", "Ⅸ")

    private fun digitReplace(input: String, table: Array<String>): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            i += Character.charCount(cp)
            if (cp in '0'.code..'9'.code) {
                sb.append(table[cp - '0'.code])
            } else {
                sb.appendCodePoint(cp)
            }
        }
        return sb.toString()
    }

    /**
     * All 54 original stylish text presets across Unicode, Sinhala, Framed, Numbers,
     * Cute, Gaming, and Luxury collections.
     */
    val presets: List<StylishPreset> = listOf(
        // 1. Core Unicode Transforms (supports live English typing on keyboard!)
        StylishPreset("bold_serif", "Bold Serif", StylishCategory.UNICODE, "Classic mathematical bold", supportsLiveTyping = true, transform = ::boldSerif),
        StylishPreset("italic_serif", "Italic Serif", StylishCategory.UNICODE, "Slanted editorial italic", supportsLiveTyping = true, transform = ::italicSerif),
        StylishPreset("bold_italic_serif", "Bold Italic", StylishCategory.UNICODE, "Expressive bold slant", supportsLiveTyping = true, transform = ::boldItalicSerif),
        StylishPreset("bold_sans", "Bold Sans", StylishCategory.UNICODE, "Modern clean bold", supportsLiveTyping = true, transform = ::boldSans),
        StylishPreset("italic_sans", "Italic Sans", StylishCategory.UNICODE, "Minimal slanted sans", supportsLiveTyping = true, transform = ::italicSans),
        StylishPreset("bold_italic_sans", "Bold Italic Sans", StylishCategory.UNICODE, "Punchy social headline", supportsLiveTyping = true, transform = ::boldItalicSans),
        StylishPreset("sans_clean", "Clean Sans", StylishCategory.UNICODE, "Soft geometric Unicode", supportsLiveTyping = true, transform = ::sansRegular),
        StylishPreset("script", "Calligraphy Script", StylishCategory.UNICODE, "Flowing handwritten script", supportsLiveTyping = true, transform = ::script),
        StylishPreset("bold_script", "Bold Script", StylishCategory.UNICODE, "Lush brush script", supportsLiveTyping = true, transform = ::boldScript),
        StylishPreset("double_struck", "Double Struck", StylishCategory.UNICODE, "Blackboard outline letters", supportsLiveTyping = true, transform = ::doubleStruck),
        StylishPreset("monospace", "Monospace", StylishCategory.UNICODE, "Retro typewriter spacing", supportsLiveTyping = true, transform = ::monospace),
        StylishPreset("fraktur", "Fraktur", StylishCategory.UNICODE, "Vintage Old English feel", supportsLiveTyping = true, transform = ::fraktur),
        StylishPreset("bold_fraktur", "Gothic Bold", StylishCategory.UNICODE, "Heavy medieval gothic", supportsLiveTyping = true, transform = ::boldFraktur),
        StylishPreset("circled", "Circled Bubbles", StylishCategory.UNICODE, "Soft outline bubbles", supportsLiveTyping = true, transform = ::circled),
        StylishPreset("filled_circled", "Dark Bubbles", StylishCategory.UNICODE, "Filled circular badges", supportsLiveTyping = true, transform = ::filledCircled),
        StylishPreset("squared", "Square Tiles", StylishCategory.UNICODE, "Crisp boxed letters", supportsLiveTyping = true, transform = ::squared),
        StylishPreset("negative_squared", "Dark Tiles", StylishCategory.UNICODE, "Solid dark tile badges", supportsLiveTyping = true, transform = ::negativeSquared),
        StylishPreset("parenthesized", "Parenthesized", StylishCategory.UNICODE, "Letters in parentheses", supportsLiveTyping = true, transform = ::parenthesized),
        StylishPreset("small_caps", "Small Caps", StylishCategory.UNICODE, "Compact editorial caps", supportsLiveTyping = true, transform = ::smallCaps),
        StylishPreset("fullwidth", "Vaporwave Wide", StylishCategory.UNICODE, "Spaced fullwidth retro", supportsLiveTyping = true, transform = ::fullwidth),
        StylishPreset("strikethrough", "Strikethrough", StylishCategory.UNICODE, "Crossed Latin text") { addCombiningLatinOnly(it, "\u0336") },
        StylishPreset("underline", "Underline", StylishCategory.UNICODE, "Clean underlined Latin") { addCombiningLatinOnly(it, "\u0332") },
        StylishPreset("double_underline", "Double Underline", StylishCategory.UNICODE, "Bold dual underline") { addCombiningLatinOnly(it, "\u0333") },
        StylishPreset("slash_through", "Slash Accent", StylishCategory.UNICODE, "Diagonal slash overlay") { addCombiningLatinOnly(it, "\u0338") },

        // 2. Number & Script Mini Styles
        StylishPreset("superscript", "Superscript", StylishCategory.NUMBERS, "Tiny raised letters & digits", supportsLiveTyping = true, transform = ::superscript),
        StylishPreset("subscript", "Subscript", StylishCategory.NUMBERS, "Tiny lowered letters & digits", supportsLiveTyping = true, transform = ::subscript),
        StylishPreset("num_bold", "Bold Numbers", StylishCategory.NUMBERS, "Heavy 𝟎𝟏𝟐𝟑 digits", supportsLiveTyping = true) { boldSerif(it) },
        StylishPreset("num_double", "Outline Numbers", StylishCategory.NUMBERS, "Hollow 𝟘𝟙𝟚𝟛 digits", supportsLiveTyping = true) { digitReplace(it, DOUBLE_STRUCK_DIGITS) },
        StylishPreset("num_keycap", "Keycap Numbers", StylishCategory.NUMBERS, "Emoji 1️⃣2️⃣3️⃣ counters") { digitReplace(it, KEYCAP_DIGITS) },
        StylishPreset("num_dotted", "Dotted Numbers", StylishCategory.NUMBERS, "List ⒈⒉⒊ digits") { digitReplace(it, DOT_NUMBERS) },
        StylishPreset("num_roman", "Roman Digits", StylishCategory.NUMBERS, "Classic ⅠⅡⅢ numerals") { digitReplace(it, ROMAN_DIGITS) },

        // 3. Cute & Love Wrappers (Sinhala & English safe!)
        StylishPreset("cute_hearts", "Sweet Hearts", StylishCategory.CUTE, "Pink heart frame") { wrap(it, "♡ ", " ♡") },
        StylishPreset("cute_teddy", "Teddy Hug", StylishCategory.CUTE, "Warm teddy border") { wrap(it, "🧸˚₊‧ ", " ‧₊˚🧸") },
        StylishPreset("cute_sparkle", "Sparkle Glow", StylishCategory.CUTE, "Soft star sparkles") { wrap(script(it), "✨ ", " ✨") },
        StylishPreset("cute_blossom", "Cherry Blossom", StylishCategory.CUTE, "Floral soft wrap") { wrap(it, "🌸·˚ ", " ˚·🌸") },
        StylishPreset("cute_ribbon", "Soft Ribbon", StylishCategory.CUTE, "Cute bow accent") { wrap(it, "୨୧ ", " ୨୧") },
        StylishPreset("cute_clouds", "Dream Clouds", StylishCategory.CUTE, "Fluffy pastel clouds") { wrap(it, "☁️⁺₊ ", " ₊⁺☁️") },
        StylishPreset("cute_angel", "Angel Wings", StylishCategory.CUTE, "Delicate wing wrap") { wrap(smallCaps(it), "ʚ♡ɞ ", " ʚ♡ɞ") },

        // 4. Framed & Social Bios
        StylishPreset("frame_royal_scroll", "Royal Scroll", StylishCategory.FRAMED, "Ornate classic frame") { wrap(it, "꧁༺ ", " ༻꧂") },
        StylishPreset("frame_starlight", "Starlight Bar", StylishCategory.FRAMED, "Minimal star brackets") { wrap(boldSans(it), "✦「 ", " 」✦") },
        StylishPreset("frame_corner", "Corner Quote", StylishCategory.FRAMED, "Crisp Japanese brackets") { wrap(it, "『 ", " 』") },
        StylishPreset("frame_ribbon_box", "Banner Box", StylishCategory.FRAMED, "Elegant line header") { "╭┈── ✦ ──┈╮\n  $it\n╰┈── ✦ ──┈╯" },
        StylishPreset("frame_arrow", "Focus Arrow", StylishCategory.FRAMED, "Directional bio highlight") { wrap(it, "➤ ", " ◀") },

        // 5. Gaming & Esports Tags
        StylishPreset("gaming_clan", "Pro Clan Tag", StylishCategory.GAMING, "Bold esports brackets") { wrap(boldSans(it), "亗 『", "』 亗") },
        StylishPreset("gaming_sniper", "Cyber Edge", StylishCategory.GAMING, "Sharp gaming divider") { wrap(boldFraktur(it), "乡 ", " 乡") },
        StylishPreset("gaming_neon", "Neon Strike", StylishCategory.GAMING, "Lightning gamer tag") { wrap(monospace(it), "⚡〖 ", " 〗⚡") },
        StylishPreset("gaming_crown", "MVP Crown", StylishCategory.GAMING, "Champion crown tag") { wrap(boldItalicSerif(it), "♛ ", " ♛") },
        StylishPreset("gaming_double", "Squad Emblem", StylishCategory.GAMING, "Dual blade emblem") { wrap(doubleStruck(it), "×͜× ", " ×͜×") },

        // 6. Luxury & Aesthetic
        StylishPreset("luxury_diamond", "Diamond Luxe", StylishCategory.LUXURY, "Minimal diamond accent") { wrap(smallCaps(it), "◆ ", " ◆") },
        StylishPreset("luxury_gold", "Golden Crown", StylishCategory.LUXURY, "Premium gold-style crown") { wrap(boldScript(it), "👑 ✦ ", " ✦ 👑") },
        StylishPreset("luxury_velvet", "Velvet Signature", StylishCategory.LUXURY, "Refined serif signature") { wrap(italicSerif(it), "— ✧ ", " ✧ —") },
        StylishPreset("luxury_minimal", "Atelier Line", StylishCategory.LUXURY, "Clean editorial separator") { decorateSpaces(smallCaps(it), " · ") },

        // 7. Sinhala Decorative Wrappers (100% Sinhala Unicode safe — never splits pillam!)
        StylishPreset("si_kundaliya", "කුණ්ඩලිය Frame", StylishCategory.SINHALA, "Traditional Sinhala ෴ frame") { wrap(it, "෴ ", " ෴") },
        StylishPreset("si_floral", "සිංහල Mal Frame", StylishCategory.SINHALA, "Lotus & blossom wrapper") { wrap(it, "✿ ༆ ", " ༆ ✿") },
        StylishPreset("si_heart_wrap", "ආදර Hearts", StylishCategory.SINHALA, "Sweet Sinhala love wrapper") { wrap(it, "💗‧₊˚ ", " ˚₊‧💗") },
        StylishPreset("si_royal", "රාජකීය Scroll", StylishCategory.SINHALA, "Royal ornamental frame") { wrap(it, "꧁༺ ", " ༻꧂") },
        StylishPreset("si_star_sep", "තරු Separator", StylishCategory.SINHALA, "Separates words with ✦") { wrap(decorateSpaces(it, " ✦ "), "✦ ", " ✦") },
        StylishPreset("si_dot_elegance", "සාන්ද්‍ර Dots", StylishCategory.SINHALA, "Minimal dot separators") { wrap(decorateSpaces(it, " • "), "✧ ", " ✧") },
        StylishPreset("si_quote_box", "උපුටා Box", StylishCategory.SINHALA, "Beautiful Sinhala quote card") { "╭── ❀ ──╮\n  $it\n╰── ❀ ──╯" },
        StylishPreset("si_teddy_wish", "ටෙඩි Wish", StylishCategory.SINHALA, "Cute teddy Sinhala wrapper") { wrap(it, "🧸✨ ", " ✨🧸") }
    )

    val liveTypingPresets: List<StylishPreset> by lazy {
        presets.filter { it.supportsLiveTyping }
    }

    fun presetById(id: String): StylishPreset? = presets.firstOrNull { it.id == id }

    /**
     * Safely transforms text for a preset ID, falling back to unmodified input for "plain".
     */
    fun apply(text: String, styleId: String): String {
        if (styleId == STYLE_PLAIN_ID || text.isEmpty()) return text
        return presetById(styleId)?.transform?.invoke(text) ?: text
    }

    /**
     * Used on live English keypresses inside the real InputMethodService.
     * Never alters Sinhala text, emojis, or multi-char symbols.
     */
    fun transformLiveKey(keyOutput: String, styleId: String): String {
        if (styleId == STYLE_PLAIN_ID || keyOutput.isEmpty()) return keyOutput
        if (containsSinhala(keyOutput)) return keyOutput
        val preset = presetById(styleId) ?: return keyOutput
        if (!preset.supportsLiveTyping) return keyOutput
        return preset.transform(keyOutput)
    }

    fun filterPresets(
        query: String,
        category: StylishCategory
    ): List<StylishPreset> {
        val q = query.trim().lowercase()
        return presets.filter { preset ->
            val categoryMatch = category == StylishCategory.ALL || preset.category == category
            val queryMatch = q.isEmpty() ||
                preset.name.lowercase().contains(q) ||
                preset.description.lowercase().contains(q) ||
                preset.category.label.lowercase().contains(q)
            categoryMatch && queryMatch
        }
    }
}

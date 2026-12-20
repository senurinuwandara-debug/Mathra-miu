package com.mathra.keyboard

sealed class KeySpec(
    open val weight: Float = 1f,
    open val testTag: String
) {
    data class CharacterKey(
        val text: String,
        val displayLabel: String = text,
        val hint: String? = null,
        val isLetter: Boolean = false,
        val isSinhala: Boolean = false,
        override val weight: Float = 1f,
        override val testTag: String = "key_$text"
    ) : KeySpec(weight, testTag)

    data class ShiftKey(
        val isSinhalaPageToggle: Boolean = false,
        override val weight: Float = 1.45f
    ) : KeySpec(weight, "key_shift")

    data class BackspaceKey(
        override val weight: Float = 1.45f
    ) : KeySpec(weight, "key_backspace")

    data class ModeKey(
        val label: String,
        val targetMode: KeyboardMode,
        override val weight: Float = 1.35f,
        override val testTag: String = "key_mode_$label"
    ) : KeySpec(weight, testTag)

    data class LanguageKey(
        override val weight: Float = 1.0f
    ) : KeySpec(weight, "key_language")

    data class EmojiKey(
        override val weight: Float = 1.0f
    ) : KeySpec(weight, "key_emoji")

    data class SpaceKey(
        val label: String,
        override val weight: Float = 3.8f
    ) : KeySpec(weight, "key_space")

    data class EnterKey(
        override val weight: Float = 1.55f
    ) : KeySpec(weight, "key_enter")
}

data class EmojiCategory(
    val id: String,
    val icon: String,
    val title: String,
    val emojis: List<String>
)

object KeyboardLayout {

    val numberRow: List<KeySpec> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
        KeySpec.CharacterKey(text = it, displayLabel = it, testTag = "key_num_$it")
    }

    val emojiCategories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "cozy",
            icon = "🧸",
            title = "Teddy",
            emojis = listOf(
                "🧸", "🍯", "💛", "🤎", "🌸", "✨", "☁️", "🧁",
                "🍪", "☕", "🍵", "🥐", "🎀", "🌷", "🫶", "🐾",
                "🌼", "🍓", "🥞", "🍰", "🐝", "🌿", "⭐", "🌙"
            )
        ),
        EmojiCategory(
            id = "smileys",
            icon = "😊",
            title = "Faces",
            emojis = listOf(
                "😀", "😃", "😄", "😊", "🥰", "😍", "🤩", "😘",
                "😂", "🤣", "😉", "😌", "🤗", "🤔", "😴", "🥳",
                "😎", "🥺", "😢", "😭", "😮", "😅", "😇", "🙃"
            )
        ),
        EmojiCategory(
            id = "hands",
            icon = "👋",
            title = "Gestures",
            emojis = listOf(
                "👋", "👍", "👎", "👏", "🙌", "🙏", "🤝", "✌️",
                "🤞", "👌", "💪", "🫶", "❤️", "🧡", "💛", "💚",
                "💙", "💜", "🤍", "💕", "💖", "💗", "💓", "🎉"
            )
        ),
        EmojiCategory(
            id = "symbols",
            icon = "⭐",
            title = "Vibes",
            emojis = listOf(
                "🔥", "💯", "✅", "⚡", "🌈", "☀️", "🌺", "🍀",
                "🎵", "🎶", "📸", "💡", "📌", "🎁", "🏆", "🚀",
                "🌍", "🇱🇰", "📱", "💬", "🔔", "💌", "🕊️", "🦋"
            )
        )
    )

    fun rowsFor(
        mode: KeyboardMode,
        language: KeyboardLanguage,
        showNumberRow: Boolean,
        shiftState: ShiftState,
        editorContext: EditorContextInfo
    ): List<List<KeySpec>> {
        return when (mode) {
            KeyboardMode.ENGLISH -> qwertyRows(
                showNumberRow = showNumberRow,
                shiftState = shiftState,
                editorContext = editorContext,
                isPhonetic = false
            )
            KeyboardMode.SINHALA_PHONETIC -> qwertyRows(
                showNumberRow = showNumberRow,
                shiftState = shiftState,
                editorContext = editorContext,
                isPhonetic = true
            )
            KeyboardMode.SINHALA -> sinhalaRows(showNumberRow, shiftedPage = false)
            KeyboardMode.SINHALA_SHIFT -> sinhalaRows(showNumberRow, shiftedPage = true)
            KeyboardMode.SYMBOLS_1 -> symbolsPage1Rows(language)
            KeyboardMode.SYMBOLS_2 -> symbolsPage2Rows(language)
            KeyboardMode.NUMBER_PAD -> numberPadRows()
            KeyboardMode.EMOJI,
            KeyboardMode.STYLISH,
            KeyboardMode.GIF,
            KeyboardMode.STICKERS,
            KeyboardMode.VOICE,
            KeyboardMode.CLIPBOARD -> emptyList()
        }
    }

    private fun qwertyRows(
        showNumberRow: Boolean,
        shiftState: ShiftState,
        editorContext: EditorContextInfo,
        isPhonetic: Boolean
    ): List<List<KeySpec>> {
        val isUpper = shiftState != ShiftState.OFF
        val phoneticHints = mapOf(
            "q" to "1", "w" to "ව", "e" to "එ", "r" to "ර", "t" to "ත",
            "y" to "ය", "u" to "උ", "i" to "ඉ", "o" to "ඔ", "p" to "ප",
            "a" to "අ", "s" to "ස", "d" to "ද", "f" to "ෆ", "g" to "ග",
            "h" to "හ", "j" to "ජ", "k" to "ක", "l" to "ල",
            "z" to "ං", "x" to "ං", "c" to "ච", "v" to "ව", "b" to "බ",
            "n" to "න", "m" to "ම"
        )
        val englishHints = mapOf(
            "q" to "1", "w" to "2", "e" to "3", "r" to "4", "t" to "5",
            "y" to "6", "u" to "7", "i" to "8", "o" to "9", "p" to "0",
            "a" to "@", "s" to "#", "d" to "$", "f" to "_", "g" to "&",
            "h" to "-", "j" to "+", "k" to "(", "l" to ")",
            "z" to "*", "x" to "\"", "c" to "'", "v" to ":", "b" to ";",
            "n" to "!", "m" to "?"
        )

        fun letter(ch: String): KeySpec.CharacterKey {
            val lower = ch.lowercase()
            return KeySpec.CharacterKey(
                text = lower,
                displayLabel = if (isUpper) lower.uppercase() else lower,
                hint = if (isPhonetic) phoneticHints[lower] else englishHints[lower],
                isLetter = true,
                testTag = "key_$lower"
            )
        }

        val rows = mutableListOf<List<KeySpec>>()
        if (showNumberRow) rows.add(numberRow)

        rows.add(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").map(::letter))
        rows.add(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map(::letter))
        rows.add(
            listOf(
                KeySpec.ShiftKey(weight = 1.45f),
                letter("z"), letter("x"), letter("c"), letter("v"),
                letter("b"), letter("n"), letter("m"),
                KeySpec.BackspaceKey(weight = 1.45f)
            )
        )

        val leftExtra = when {
            editorContext.isEmailField -> KeySpec.CharacterKey("@", "@", testTag = "key_at")
            editorContext.isUriField -> KeySpec.CharacterKey("/", "/", testTag = "key_slash")
            else -> KeySpec.CharacterKey(",", ",", testTag = "key_comma")
        }
        val rightExtra = KeySpec.CharacterKey(".", ".", testTag = "key_period")
        val spaceLabel = if (isPhonetic) "◂  මත්‍රා · Singlish  ▸" else "◂  Mathra · EN  ▸"

        rows.add(
            listOf(
                KeySpec.ModeKey("?123", KeyboardMode.SYMBOLS_1, weight = 1.35f, testTag = "key_symbols"),
                KeySpec.LanguageKey(weight = 1.0f),
                leftExtra.copy(weight = 0.85f),
                KeySpec.SpaceKey(label = spaceLabel, weight = 3.8f),
                rightExtra.copy(weight = 0.85f),
                KeySpec.EnterKey(weight = 1.55f)
            )
        )
        return rows
    }

    private fun sinhalaRows(
        showNumberRow: Boolean,
        shiftedPage: Boolean
    ): List<List<KeySpec>> {
        fun si(
            glyph: String,
            label: String = glyph,
            hint: String? = null,
            tag: String = "key_si_${glyph.hashCode()}"
        ) = KeySpec.CharacterKey(
            text = glyph,
            displayLabel = label,
            hint = hint,
            isLetter = false,
            isSinhala = true,
            testTag = tag
        )

        val rows = mutableListOf<List<KeySpec>>()
        if (showNumberRow) rows.add(numberRow)

        if (!shiftedPage) {
            rows.add(
                listOf(
                    si("ු", "◌ු"), si("ූ", "◌ූ"), si("ෙ", "◌ෙ"), si("ර"),
                    si("ත"), si("ය"), si("උ"), si("ඉ"),
                    si("ඔ"), si("ප")
                )
            )
            rows.add(
                listOf(
                    si("්", "◌්"), si("ස"), si("ද"), si("ෆ"),
                    si("ග"), si("හ"), si("ජ"), si("ක"),
                    si("ල"), si("ා", "◌ා")
                )
            )
            rows.add(
                listOf(
                    KeySpec.ShiftKey(isSinhalaPageToggle = true, weight = 1.35f),
                    si("ැ", "◌ැ"), si("ි", "◌ි"), si("ච"),
                    si("ව"), si("බ"), si("න"), si("ම"),
                    KeySpec.BackspaceKey(weight = 1.35f)
                )
            )
        } else {
            // Extended Sinhala vowels, aspirates, prenasalized consonants & conjunct helpers
            rows.add(
                listOf(
                    si("අ"), si("ආ"), si("ඇ"), si("ඈ"),
                    si("ඊ"), si("ඌ"), si("එ"), si("ඒ"),
                    si("ඕ"), si("ණ")
                )
            )
            rows.add(
                listOf(
                    si("ට"), si("ඩ"), si("ළ"), si("ශ"),
                    si("ෂ"), si("ඛ"), si("ඝ"), si("ථ"),
                    si("ධ"), si("භ")
                )
            )
            rows.add(
                listOf(
                    KeySpec.ShiftKey(isSinhalaPageToggle = true, weight = 1.3f),
                    si("ඟ"), si("ඬ"), si("ඳ"), si("ඹ"),
                    si(SinhalaPhoneticEngine.YANSAYA_TOKEN, "◌්‍ය", tag = "key_si_yansaya"),
                    si(SinhalaPhoneticEngine.RAKARANSAYA_TOKEN, "◌්‍ර", tag = "key_si_rakaransaya"),
                    si("ං", "◌ං"),
                    KeySpec.BackspaceKey(weight = 1.3f)
                )
            )
        }

        rows.add(
            listOf(
                KeySpec.ModeKey("?123", KeyboardMode.SYMBOLS_1, weight = 1.35f, testTag = "key_symbols"),
                KeySpec.LanguageKey(weight = 1.0f),
                KeySpec.CharacterKey(",", ",", testTag = "key_comma", weight = 0.85f),
                KeySpec.SpaceKey(label = "◂  මත්‍රා · සිං  ▸", weight = 3.8f),
                KeySpec.CharacterKey(".", ".", testTag = "key_period", weight = 0.85f),
                KeySpec.EnterKey(weight = 1.55f)
            )
        )
        return rows
    }

    private fun symbolsPage1Rows(language: KeyboardLanguage): List<List<KeySpec>> {
        val backMode = modeForLanguage(language)
        val backLabel = when (language) {
            KeyboardLanguage.ENGLISH -> "ABC"
            KeyboardLanguage.SINHALA -> "සිං"
            KeyboardLanguage.SINHALA_PHONETIC -> "SI·P"
        }
        val isSinhalaMode = language != KeyboardLanguage.ENGLISH
        fun sym(ch: String, label: String = ch) =
            KeySpec.CharacterKey(text = ch, displayLabel = label, isSinhala = ch == "෴" || ch == "රු.", testTag = "key_sym_$ch")

        val row2 = if (isSinhalaMode) {
            listOf(sym("රු."), sym("෴"), sym("ං", "◌ං"), sym("ඃ", "◌ඃ"), sym("ෘ", "◌ෘ"), sym("ෛ", "◌ෛ"), sym("ෞ", "◌ෞ"), sym("("), sym(")"), sym("/"))
        } else {
            listOf(sym("@"), sym("#"), sym("$"), sym("_"), sym("&"), sym("-"), sym("+"), sym("("), sym(")"), sym("/"))
        }

        return listOf(
            numberRow,
            row2,
            listOf(
                KeySpec.ModeKey("=\\<", KeyboardMode.SYMBOLS_2, weight = 1.45f, testTag = "key_symbols_2"),
                sym("*"), sym("\""), sym("'"), sym(":"), sym(";"), sym("!"), sym("?"),
                KeySpec.BackspaceKey(weight = 1.45f)
            ),
            listOf(
                KeySpec.ModeKey(backLabel, backMode, weight = 1.35f, testTag = "key_letters"),
                KeySpec.LanguageKey(weight = 1.0f),
                sym(",").copy(weight = 0.85f),
                KeySpec.SpaceKey(label = "◂  ${language.displayName}  ▸", weight = 3.8f),
                sym(".").copy(weight = 0.85f),
                KeySpec.EnterKey(weight = 1.55f)
            )
        )
    }

    private fun symbolsPage2Rows(language: KeyboardLanguage): List<List<KeySpec>> {
        val backMode = modeForLanguage(language)
        val backLabel = when (language) {
            KeyboardLanguage.ENGLISH -> "ABC"
            KeyboardLanguage.SINHALA -> "සිං"
            KeyboardLanguage.SINHALA_PHONETIC -> "SI·P"
        }
        fun sym(ch: String) = KeySpec.CharacterKey(text = ch, displayLabel = ch, testTag = "key_sym2_$ch")

        return listOf(
            listOf(sym("~"), sym("`"), sym("|"), sym("•"), sym("√"), sym("π"), sym("÷"), sym("×"), sym("§"), sym("—")),
            listOf(sym("£"), sym("¢"), sym("€"), sym("¥"), sym("^"), sym("°"), sym("="), sym("{"), sym("}"), sym("…")),
            listOf(
                KeySpec.ModeKey("?123", KeyboardMode.SYMBOLS_1, weight = 1.45f, testTag = "key_symbols_1"),
                sym("%"), sym("“"), sym("”"), sym("෴"), sym("✓"), sym("["), sym("]"),
                KeySpec.BackspaceKey(weight = 1.45f)
            ),
            listOf(
                KeySpec.ModeKey(backLabel, backMode, weight = 1.35f, testTag = "key_letters"),
                KeySpec.LanguageKey(weight = 1.0f),
                sym("@").copy(weight = 0.85f),
                KeySpec.SpaceKey(label = "◂  ${language.displayName}  ▸", weight = 3.8f),
                sym("#").copy(weight = 0.85f),
                KeySpec.EnterKey(weight = 1.55f)
            )
        )
    }

    private fun numberPadRows(): List<List<KeySpec>> {
        fun num(ch: String) = KeySpec.CharacterKey(text = ch, displayLabel = ch, testTag = "key_pad_$ch")
        return listOf(
            listOf(num("1"), num("2"), num("3"), num("-")),
            listOf(num("4"), num("5"), num("6"), num("+")),
            listOf(num("7"), num("8"), num("9"), KeySpec.BackspaceKey(weight = 1f)),
            listOf(num("*"), num("0"), num("."), KeySpec.EnterKey(weight = 1f))
        )
    }

    fun modeForLanguage(language: KeyboardLanguage): KeyboardMode = when (language) {
        KeyboardLanguage.ENGLISH -> KeyboardMode.ENGLISH
        KeyboardLanguage.SINHALA -> KeyboardMode.SINHALA
        KeyboardLanguage.SINHALA_PHONETIC -> KeyboardMode.SINHALA_PHONETIC
    }
}

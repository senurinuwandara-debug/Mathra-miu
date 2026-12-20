package com.mathra.keyboard

enum class ToolbarAction(
    val id: String,
    val label: String,
    val hideInPrivateField: Boolean = false
) {
    EMOJI("emoji", "Emoji", hideInPrivateField = false),
    GIF("gif", "GIF", hideInPrivateField = true),
    STICKERS("stickers", "Stickers", hideInPrivateField = true),
    VOICE("voice", "Voice", hideInPrivateField = true),
    CLIPBOARD("clipboard", "Clipboard", hideInPrivateField = true),
    STYLISH("stylish", "Stylish", hideInPrivateField = true),
    THEMES("themes", "Themes", hideInPrivateField = false),
    SETTINGS("settings", "Settings", hideInPrivateField = false);

    companion object {
        val defaultOrder: List<ToolbarAction> = listOf(
            EMOJI, GIF, STICKERS, VOICE, CLIPBOARD, STYLISH, THEMES, SETTINGS
        )
        val defaultEnabledIds: Set<String> = defaultOrder.map { it.id }.toSet()

        fun fromId(id: String): ToolbarAction? = entries.firstOrNull { it.id == id }
    }
}

enum class EmojiSkinTone(val id: String, val modifier: String, val label: String, val swatch: String) {
    DEFAULT("default", "", "Default", "👋"),
    LIGHT("light", "\uD83C\uDFFB", "Light", "👋🏻"),
    MEDIUM_LIGHT("medium_light", "\uD83C\uDFFC", "Med-Light", "👋🏼"),
    MEDIUM("medium", "\uD83C\uDFFD", "Medium", "👋🏽"),
    MEDIUM_DARK("medium_dark", "\uD83C\uDFFE", "Med-Dark", "👋🏾"),
    DARK("dark", "\uD83C\uDFFF", "Dark", "👋🏿");

    companion object {
        fun fromId(id: String): EmojiSkinTone = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

enum class VoiceLanguage(val tag: String, val label: String, val shortLabel: String) {
    ENGLISH("en-US", "English (US)", "EN"),
    SINHALA("si-LK", "සිංහල (Sri Lanka)", "සිං");

    companion object {
        fun fromTag(tag: String): VoiceLanguage = entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}

data class TextShortcut(
    val id: String,
    val trigger: String,
    val expansion: String,
    val isSinhala: Boolean = false
)

data class ClipboardEntry(
    val id: String,
    val text: String,
    val timestampMs: Long,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false
)

data class GifItem(
    val id: String,
    val title: String,
    val category: String,
    val url: String,
    val previewUrl: String
)

data class SmartFeaturesState(
    val recentEmojis: List<String> = emptyList(),
    val favoriteEmojis: Set<String> = setOf("🧸", "❤️", "😊", "✨", "🙏", "🇱🇰"),
    val frequentEmojiCounts: Map<String, Int> = emptyMap(),
    val selectedSkinTone: EmojiSkinTone = EmojiSkinTone.DEFAULT,
    val emojiToolbarFavorites: List<String> = listOf("🧸", "😂", "❤️", "🙏", "🔥", "✨"),
    val recentStickers: List<String> = emptyList(),
    val favoriteStickers: Set<String> = setOf("teddy_hi", "love_heart", "si_ayubowan"),
    val recentGifs: List<GifItem> = emptyList(),
    val favoriteGifs: List<GifItem> = emptyList(),
    val clipboardItems: List<ClipboardEntry> = emptyList(),
    val clipboardHistoryEnabled: Boolean = true,
    val personalDictionary: List<String> = emptyList(),
    val wordFrequency: Map<String, Int> = emptyMap(),
    val shortcuts: List<TextShortcut> = defaultShortcuts,
    val toolbarOrder: List<ToolbarAction> = ToolbarAction.defaultOrder,
    val enabledToolbarIds: Set<String> = ToolbarAction.defaultEnabledIds,
    val onlineGifEnabled: Boolean = false,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.ENGLISH
) {
    fun visibleToolbarActions(isPrivateField: Boolean): List<ToolbarAction> {
        return toolbarOrder.filter { action ->
            action.id in enabledToolbarIds && (!isPrivateField || !action.hideInPrivateField)
        }
    }

    val frequentlyUsedEmojis: List<String>
        get() = frequentEmojiCounts.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(24)

    val sortedClipboardItems: List<ClipboardEntry>
        get() = clipboardItems.sortedWith(
            compareByDescending<ClipboardEntry> { it.isPinned }
                .thenByDescending { it.isFavorite }
                .thenByDescending { it.timestampMs }
        )

    companion object {
        val defaultShortcuts: List<TextShortcut> = listOf(
            TextShortcut("sc_omw", "omw", "On my way!", isSinhala = false),
            TextShortcut("sc_ty", "ty", "Thank you so much!", isSinhala = false),
            TextShortcut("sc_gm", "gm", "Good morning! ☀️", isSinhala = false),
            TextShortcut("sc_ayb", "ayb", "ආයුබෝවන්! 🙏", isSinhala = true),
            TextShortcut("sc_khd", "khd", "කොහොමද ඔයාට?", isSinhala = true),
            TextShortcut("sc_sth", "sth", "බොහොම ස්තූතියි! 🧸", isSinhala = true)
        )
    }
}

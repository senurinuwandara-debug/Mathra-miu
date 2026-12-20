package com.mathra.keyboard

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

private val Context.smartFeaturesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mathra_smart_features_store"
)

/**
 * Local-only DataStore repository for Phase 06 Smart Features.
 * Zero cloud uploads, zero background clipboard monitoring, zero secret logging.
 * Uses AtomicLong mutation versioning to keep in-memory state race-free across edits.
 */
class SmartFeaturesRepository private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutationVersion = AtomicLong(0L)

    private val _state = MutableStateFlow(SmartFeaturesState())
    val state: StateFlow<SmartFeaturesState> = _state.asStateFlow()

    init {
        scope.launch {
            context.smartFeaturesDataStore.data.collect { prefs ->
                if (mutationVersion.get() == 0L) {
                    _state.value = decodeState(prefs)
                }
            }
        }
    }

    private suspend fun editAndSync(
        updater: (SmartFeaturesState) -> SmartFeaturesState,
        writer: (MutablePreferences, SmartFeaturesState) -> Unit
    ) {
        mutationVersion.incrementAndGet()
        val next = updater(_state.value)
        _state.value = next
        context.smartFeaturesDataStore.edit { prefs ->
            writer(prefs, next)
        }
    }

    // ---- Emoji state ----
    suspend fun recordEmojiUsed(emoji: String) {
        if (emoji.isBlank()) return
        editAndSync(
            updater = { current ->
                val updatedRecents = (listOf(emoji) + current.recentEmojis.filterNot { it == emoji })
                    .take(MAX_RECENTS)
                val updatedCounts = current.frequentEmojiCounts.toMutableMap()
                updatedCounts[emoji] = (updatedCounts[emoji] ?: 0) + 1
                val trimmedCounts = updatedCounts.entries
                    .sortedByDescending { it.value }
                    .take(MAX_FREQUENT_EMOJIS)
                    .associate { it.key to it.value }
                current.copy(
                    recentEmojis = updatedRecents,
                    frequentEmojiCounts = trimmedCounts
                )
            },
            writer = { prefs, next ->
                prefs[KEY_RECENT_EMOJIS] = encodeStringList(next.recentEmojis)
                prefs[KEY_FREQUENT_EMOJI_COUNTS] = encodeStringIntMap(next.frequentEmojiCounts)
            }
        )
    }

    suspend fun toggleFavoriteEmoji(emoji: String) {
        editAndSync(
            updater = { current ->
                val updated = if (emoji in current.favoriteEmojis) {
                    current.favoriteEmojis - emoji
                } else {
                    current.favoriteEmojis + emoji
                }
                current.copy(favoriteEmojis = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_FAVORITE_EMOJIS] = encodeStringList(next.favoriteEmojis.toList())
            }
        )
    }

    suspend fun setSelectedSkinTone(tone: EmojiSkinTone) {
        editAndSync(
            updater = { it.copy(selectedSkinTone = tone) },
            writer = { prefs, next -> prefs[KEY_SKIN_TONE] = next.selectedSkinTone.id }
        )
    }

    suspend fun toggleEmojiToolbarFavorite(emoji: String) {
        editAndSync(
            updater = { current ->
                val updated = if (emoji in current.emojiToolbarFavorites) {
                    current.emojiToolbarFavorites.filterNot { it == emoji }
                } else {
                    (current.emojiToolbarFavorites + emoji).takeLast(10)
                }
                current.copy(emojiToolbarFavorites = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_EMOJI_TOOLBAR_FAVS] = encodeStringList(next.emojiToolbarFavorites)
            }
        )
    }

    // ---- Sticker state ----
    suspend fun recordStickerUsed(stickerId: String) {
        editAndSync(
            updater = { current ->
                val updated = (listOf(stickerId) + current.recentStickers.filterNot { it == stickerId })
                    .take(MAX_RECENTS)
                current.copy(recentStickers = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_RECENT_STICKERS] = encodeStringList(next.recentStickers)
            }
        )
    }

    suspend fun toggleFavoriteSticker(stickerId: String) {
        editAndSync(
            updater = { current ->
                val updated = if (stickerId in current.favoriteStickers) {
                    current.favoriteStickers - stickerId
                } else {
                    current.favoriteStickers + stickerId
                }
                current.copy(favoriteStickers = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_FAVORITE_STICKERS] = encodeStringList(next.favoriteStickers.toList())
            }
        )
    }

    // ---- GIF state ----
    suspend fun recordGifUsed(gif: GifItem) {
        editAndSync(
            updater = { current ->
                val updated = (listOf(gif) + current.recentGifs.filterNot { it.id == gif.id }).take(24)
                current.copy(recentGifs = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_RECENT_GIFS] = encodeGifs(next.recentGifs)
            }
        )
    }

    suspend fun toggleFavoriteGif(gif: GifItem) {
        editAndSync(
            updater = { current ->
                val exists = current.favoriteGifs.any { it.id == gif.id }
                val updated = if (exists) {
                    current.favoriteGifs.filterNot { it.id == gif.id }
                } else {
                    (listOf(gif) + current.favoriteGifs).take(40)
                }
                current.copy(favoriteGifs = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_FAVORITE_GIFS] = encodeGifs(next.favoriteGifs)
            }
        )
    }

    suspend fun setOnlineGifEnabled(enabled: Boolean) {
        editAndSync(
            updater = { it.copy(onlineGifEnabled = enabled) },
            writer = { prefs, next -> prefs[KEY_ONLINE_GIF_ENABLED] = next.onlineGifEnabled }
        )
    }

    // ---- Clipboard Manager (strictly user-initiated, never background monitored) ----
    suspend fun saveClipboardEntry(text: String): Boolean {
        val cleaned = text.trim()
        if (cleaned.isEmpty() || !_state.value.clipboardHistoryEnabled) return false
        val safeText = cleaned.take(MAX_CLIPBOARD_LENGTH)
        editAndSync(
            updater = { current ->
                val existing = current.clipboardItems.firstOrNull { it.text == safeText }
                val updated = if (existing != null) {
                    listOf(existing.copy(timestampMs = System.currentTimeMillis())) +
                        current.clipboardItems.filterNot { it.id == existing.id }
                } else {
                    val newEntry = ClipboardEntry(
                        id = "clip_${UUID.randomUUID().toString().take(8)}",
                        text = safeText,
                        timestampMs = System.currentTimeMillis()
                    )
                    (listOf(newEntry) + current.clipboardItems)
                        .sortedByDescending { if (it.isPinned) Long.MAX_VALUE else it.timestampMs }
                        .take(MAX_CLIPBOARD_ITEMS)
                }
                current.copy(clipboardItems = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_CLIPBOARD_ITEMS] = encodeClipboard(next.clipboardItems)
            }
        )
        return true
    }

    suspend fun togglePinClipboard(id: String) {
        editAndSync(
            updater = { current ->
                current.copy(
                    clipboardItems = current.clipboardItems.map {
                        if (it.id == id) it.copy(isPinned = !it.isPinned) else it
                    }
                )
            },
            writer = { prefs, next ->
                prefs[KEY_CLIPBOARD_ITEMS] = encodeClipboard(next.clipboardItems)
            }
        )
    }

    suspend fun toggleFavoriteClipboard(id: String) {
        editAndSync(
            updater = { current ->
                current.copy(
                    clipboardItems = current.clipboardItems.map {
                        if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
                    }
                )
            },
            writer = { prefs, next ->
                prefs[KEY_CLIPBOARD_ITEMS] = encodeClipboard(next.clipboardItems)
            }
        )
    }

    suspend fun deleteClipboardEntry(id: String) {
        editAndSync(
            updater = { current ->
                current.copy(clipboardItems = current.clipboardItems.filterNot { it.id == id })
            },
            writer = { prefs, next ->
                prefs[KEY_CLIPBOARD_ITEMS] = encodeClipboard(next.clipboardItems)
            }
        )
    }

    suspend fun clearClipboardHistory(keepPinned: Boolean = true) {
        editAndSync(
            updater = { current ->
                val remaining = if (keepPinned) {
                    current.clipboardItems.filter { it.isPinned }
                } else {
                    emptyList()
                }
                current.copy(clipboardItems = remaining)
            },
            writer = { prefs, next ->
                prefs[KEY_CLIPBOARD_ITEMS] = encodeClipboard(next.clipboardItems)
            }
        )
    }

    suspend fun setClipboardHistoryEnabled(enabled: Boolean) {
        editAndSync(
            updater = { it.copy(clipboardHistoryEnabled = enabled) },
            writer = { prefs, next -> prefs[KEY_CLIPBOARD_ENABLED] = next.clipboardHistoryEnabled }
        )
    }

    // ---- Personal Dictionary & Word Frequency (never updated in private fields) ----
    suspend fun addPersonalWord(rawWord: String): Boolean {
        val word = rawWord.trim()
        if (word.length < 2 || word.contains(' ')) return false
        editAndSync(
            updater = { current ->
                if (current.personalDictionary.any { it.equals(word, ignoreCase = true) }) {
                    current
                } else {
                    current.copy(
                        personalDictionary = (listOf(word) + current.personalDictionary)
                            .take(MAX_DICTIONARY_WORDS)
                    )
                }
            },
            writer = { prefs, next ->
                prefs[KEY_PERSONAL_DICT] = encodeStringList(next.personalDictionary)
            }
        )
        return true
    }

    suspend fun removePersonalWord(word: String) {
        editAndSync(
            updater = { current ->
                current.copy(
                    personalDictionary = current.personalDictionary.filterNot { it == word }
                )
            },
            writer = { prefs, next ->
                prefs[KEY_PERSONAL_DICT] = encodeStringList(next.personalDictionary)
            }
        )
    }

    suspend fun recordWordUsed(word: String) {
        val cleaned = word.trim()
        if (cleaned.length < 2 || cleaned.length > 32) return
        val key = cleaned.lowercase()
        editAndSync(
            updater = { current ->
                val updated = current.wordFrequency.toMutableMap()
                updated[key] = (updated[key] ?: 0) + 1
                val trimmed = updated.entries
                    .sortedByDescending { it.value }
                    .take(MAX_WORD_FREQUENCY_ENTRIES)
                    .associate { it.key to it.value }
                current.copy(wordFrequency = trimmed)
            },
            writer = { prefs, next ->
                prefs[KEY_WORD_FREQUENCY] = encodeStringIntMap(next.wordFrequency)
            }
        )
    }

    suspend fun clearLearnedWords() {
        editAndSync(
            updater = { it.copy(personalDictionary = emptyList(), wordFrequency = emptyMap()) },
            writer = { prefs, _ ->
                prefs[KEY_PERSONAL_DICT] = "[]"
                prefs[KEY_WORD_FREQUENCY] = "{}"
            }
        )
    }

    // ---- Custom Text Shortcuts ----
    suspend fun addOrUpdateShortcut(
        id: String? = null,
        trigger: String,
        expansion: String,
        isSinhala: Boolean
    ): Boolean {
        val cleanTrigger = trigger.trim().lowercase()
        val cleanExpansion = expansion.trim()
        if (cleanTrigger.isEmpty() || cleanExpansion.isEmpty() || cleanTrigger.contains(' ')) return false
        editAndSync(
            updater = { current ->
                val targetId = id ?: "sc_${UUID.randomUUID().toString().take(8)}"
                val newItem = TextShortcut(targetId, cleanTrigger, cleanExpansion, isSinhala)
                val withoutMatch = current.shortcuts.filterNot {
                    it.id == targetId || it.trigger.equals(cleanTrigger, ignoreCase = true)
                }
                current.copy(shortcuts = listOf(newItem) + withoutMatch)
            },
            writer = { prefs, next ->
                prefs[KEY_SHORTCUTS] = encodeShortcuts(next.shortcuts)
            }
        )
        return true
    }

    suspend fun deleteShortcut(id: String) {
        editAndSync(
            updater = { current ->
                current.copy(shortcuts = current.shortcuts.filterNot { it.id == id })
            },
            writer = { prefs, next ->
                prefs[KEY_SHORTCUTS] = encodeShortcuts(next.shortcuts)
            }
        )
    }

    // ---- Customizable Keyboard Toolbar ----
    suspend fun toggleToolbarAction(action: ToolbarAction) {
        editAndSync(
            updater = { current ->
                val updated = if (action.id in current.enabledToolbarIds) {
                    if (current.enabledToolbarIds.size <= 1) current.enabledToolbarIds
                    else current.enabledToolbarIds - action.id
                } else {
                    current.enabledToolbarIds + action.id
                }
                current.copy(enabledToolbarIds = updated)
            },
            writer = { prefs, next ->
                prefs[KEY_TOOLBAR_ENABLED] = encodeStringList(next.enabledToolbarIds.toList())
            }
        )
    }

    suspend fun moveToolbarAction(action: ToolbarAction, moveEarlier: Boolean) {
        editAndSync(
            updater = { current ->
                val list = current.toolbarOrder.toMutableList()
                val idx = list.indexOf(action)
                if (idx == -1) return@editAndSync current
                val target = if (moveEarlier) idx - 1 else idx + 1
                if (target !in list.indices) return@editAndSync current
                val tmp = list[idx]
                list[idx] = list[target]
                list[target] = tmp
                current.copy(toolbarOrder = list)
            },
            writer = { prefs, next ->
                prefs[KEY_TOOLBAR_ORDER] = encodeStringList(next.toolbarOrder.map { it.id })
            }
        )
    }

    suspend fun resetToolbar() {
        editAndSync(
            updater = {
                it.copy(
                    toolbarOrder = ToolbarAction.defaultOrder,
                    enabledToolbarIds = ToolbarAction.defaultEnabledIds
                )
            },
            writer = { prefs, next ->
                prefs[KEY_TOOLBAR_ORDER] = encodeStringList(next.toolbarOrder.map { it.id })
                prefs[KEY_TOOLBAR_ENABLED] = encodeStringList(next.enabledToolbarIds.toList())
            }
        )
    }

    // ---- Voice Language ----
    suspend fun setVoiceLanguage(language: VoiceLanguage) {
        editAndSync(
            updater = { it.copy(voiceLanguage = language) },
            writer = { prefs, next -> prefs[KEY_VOICE_LANGUAGE] = next.voiceLanguage.tag }
        )
    }

    private fun decodeState(prefs: Preferences): SmartFeaturesState {
        val default = SmartFeaturesState()
        val rawOrder = decodeStringList(prefs[KEY_TOOLBAR_ORDER])
            .mapNotNull { ToolbarAction.fromId(it) }
        val resolvedOrder = if (rawOrder.isEmpty()) {
            default.toolbarOrder
        } else {
            val missing = ToolbarAction.defaultOrder.filterNot { it in rawOrder }
            rawOrder + missing
        }
        val rawEnabled = decodeStringList(prefs[KEY_TOOLBAR_ENABLED]).toSet()
        val resolvedEnabled = if (rawEnabled.isEmpty()) default.enabledToolbarIds else rawEnabled

        return SmartFeaturesState(
            recentEmojis = decodeStringList(prefs[KEY_RECENT_EMOJIS]),
            favoriteEmojis = prefs[KEY_FAVORITE_EMOJIS]?.let { decodeStringList(it).toSet() }
                ?: default.favoriteEmojis,
            frequentEmojiCounts = decodeStringIntMap(prefs[KEY_FREQUENT_EMOJI_COUNTS]),
            selectedSkinTone = prefs[KEY_SKIN_TONE]?.let { EmojiSkinTone.fromId(it) }
                ?: EmojiSkinTone.DEFAULT,
            emojiToolbarFavorites = prefs[KEY_EMOJI_TOOLBAR_FAVS]?.let { decodeStringList(it) }
                ?.ifEmpty { default.emojiToolbarFavorites } ?: default.emojiToolbarFavorites,
            recentStickers = decodeStringList(prefs[KEY_RECENT_STICKERS]),
            favoriteStickers = prefs[KEY_FAVORITE_STICKERS]?.let { decodeStringList(it).toSet() }
                ?: default.favoriteStickers,
            recentGifs = decodeGifs(prefs[KEY_RECENT_GIFS]),
            favoriteGifs = decodeGifs(prefs[KEY_FAVORITE_GIFS]),
            clipboardItems = decodeClipboard(prefs[KEY_CLIPBOARD_ITEMS]),
            clipboardHistoryEnabled = prefs[KEY_CLIPBOARD_ENABLED] ?: true,
            personalDictionary = decodeStringList(prefs[KEY_PERSONAL_DICT]),
            wordFrequency = decodeStringIntMap(prefs[KEY_WORD_FREQUENCY]),
            shortcuts = prefs[KEY_SHORTCUTS]?.let { decodeShortcuts(it) } ?: default.shortcuts,
            toolbarOrder = resolvedOrder,
            enabledToolbarIds = resolvedEnabled,
            onlineGifEnabled = prefs[KEY_ONLINE_GIF_ENABLED] ?: false,
            voiceLanguage = prefs[KEY_VOICE_LANGUAGE]?.let { VoiceLanguage.fromTag(it) }
                ?: VoiceLanguage.ENGLISH
        )
    }

    private fun encodeStringList(list: List<String>): String =
        JSONArray().apply { list.forEach { put(it) } }.toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.optString(it) }.filter { it.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    private fun encodeStringIntMap(map: Map<String, Int>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

    private fun decodeStringIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key -> put(key, obj.optInt(key, 0)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeShortcuts(items: List<TextShortcut>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("trigger", item.trigger)
                put("expansion", item.expansion)
                put("isSinhala", item.isSinhala)
            })
        }
    }.toString()

    private fun decodeShortcuts(raw: String?): List<TextShortcut> {
        if (raw.isNullOrBlank()) return SmartFeaturesState.defaultShortcuts
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                TextShortcut(
                    id = o.optString("id"),
                    trigger = o.optString("trigger"),
                    expansion = o.optString("expansion"),
                    isSinhala = o.optBoolean("isSinhala", false)
                )
            }.filter { it.trigger.isNotEmpty() && it.expansion.isNotEmpty() }
        }.getOrDefault(SmartFeaturesState.defaultShortcuts)
    }

    private fun encodeClipboard(items: List<ClipboardEntry>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("timestampMs", item.timestampMs)
                put("isPinned", item.isPinned)
                put("isFavorite", item.isFavorite)
            })
        }
    }.toString()

    private fun decodeClipboard(raw: String?): List<ClipboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                ClipboardEntry(
                    id = o.optString("id"),
                    text = o.optString("text"),
                    timestampMs = o.optLong("timestampMs", 0L),
                    isPinned = o.optBoolean("isPinned", false),
                    isFavorite = o.optBoolean("isFavorite", false)
                )
            }.filter { it.text.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    private fun encodeGifs(items: List<GifItem>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("category", item.category)
                put("url", item.url)
                put("previewUrl", item.previewUrl)
            })
        }
    }.toString()

    private fun decodeGifs(raw: String?): List<GifItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                GifItem(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    category = o.optString("category"),
                    url = o.optString("url"),
                    previewUrl = o.optString("previewUrl")
                )
            }.filter { it.id.isNotEmpty() && it.url.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val MAX_RECENTS = 32
        private const val MAX_FREQUENT_EMOJIS = 48
        private const val MAX_CLIPBOARD_ITEMS = 40
        private const val MAX_CLIPBOARD_LENGTH = 2000
        private const val MAX_DICTIONARY_WORDS = 200
        private const val MAX_WORD_FREQUENCY_ENTRIES = 300

        private val KEY_RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        private val KEY_FAVORITE_EMOJIS = stringPreferencesKey("favorite_emojis")
        private val KEY_FREQUENT_EMOJI_COUNTS = stringPreferencesKey("frequent_emoji_counts")
        private val KEY_SKIN_TONE = stringPreferencesKey("emoji_skin_tone")
        private val KEY_EMOJI_TOOLBAR_FAVS = stringPreferencesKey("emoji_toolbar_favs")
        private val KEY_RECENT_STICKERS = stringPreferencesKey("recent_stickers")
        private val KEY_FAVORITE_STICKERS = stringPreferencesKey("favorite_stickers")
        private val KEY_RECENT_GIFS = stringPreferencesKey("recent_gifs")
        private val KEY_FAVORITE_GIFS = stringPreferencesKey("favorite_gifs")
        private val KEY_ONLINE_GIF_ENABLED = booleanPreferencesKey("online_gif_enabled")
        private val KEY_CLIPBOARD_ITEMS = stringPreferencesKey("clipboard_items")
        private val KEY_CLIPBOARD_ENABLED = booleanPreferencesKey("clipboard_history_enabled")
        private val KEY_PERSONAL_DICT = stringPreferencesKey("personal_dictionary")
        private val KEY_WORD_FREQUENCY = stringPreferencesKey("word_frequency")
        private val KEY_SHORTCUTS = stringPreferencesKey("text_shortcuts")
        private val KEY_TOOLBAR_ORDER = stringPreferencesKey("toolbar_order")
        private val KEY_TOOLBAR_ENABLED = stringPreferencesKey("toolbar_enabled")
        private val KEY_VOICE_LANGUAGE = stringPreferencesKey("voice_language")

        @Volatile
        private var INSTANCE: SmartFeaturesRepository? = null

        fun getInstance(context: Context): SmartFeaturesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SmartFeaturesRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}

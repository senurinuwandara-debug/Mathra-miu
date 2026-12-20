package com.mathra.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

private val Context.stylishDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mathra_stylish_store"
)

data class StylishStoreState(
    val favoriteStyleIds: Set<String> = setOf("bold_serif", "script", "si_kundaliya"),
    val recentStyleIds: List<String> = listOf("bold_serif", "script", "cute_hearts"),
    val favoriteSymbols: Set<String> = setOf("✦", "♡", "෴"),
    val favoriteTemplates: Set<String> = emptySet(),
    val activeKeyboardStyleId: String = StylishTextEngine.STYLE_PLAIN_ID,
    val isLoaded: Boolean = false
)

/**
 * Local-only Jetpack DataStore repository for stylish text favorites,
 * recently used styles, saved symbols/templates, and the active keyboard style.
 * Zero network calls and zero typed-text logging.
 */
class StylishStoreRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.stylishDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(StylishStoreState())
    val state: StateFlow<StylishStoreState> = _state.asStateFlow()
    private val mutationVersion = AtomicLong(0L)

    init {
        scope.launch {
            dataStore.data.collectLatest { prefs ->
                val observed = mutationVersion.get()
                val decoded = decode(prefs)
                if (mutationVersion.get() == observed) {
                    _state.value = decoded
                }
            }
        }
    }

    private fun decode(prefs: Preferences): StylishStoreState {
        val favStyles = prefs[KEY_FAV_STYLES] ?: setOf("bold_serif", "script", "si_kundaliya")
        val recents = prefs[KEY_RECENT_STYLES]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.take(16)
            ?: listOf("bold_serif", "script", "cute_hearts")
        val favSymbols = prefs[KEY_FAV_SYMBOLS] ?: setOf("✦", "♡", "෴")
        val favTemplates = prefs[KEY_FAV_TEMPLATES] ?: emptySet()
        val rawActive = prefs[KEY_ACTIVE_KEYBOARD_STYLE] ?: StylishTextEngine.STYLE_PLAIN_ID
        val resolvedActive = if (rawActive == StylishTextEngine.STYLE_PLAIN_ID ||
            StylishTextEngine.presetById(rawActive)?.supportsLiveTyping == true
        ) {
            rawActive
        } else {
            StylishTextEngine.STYLE_PLAIN_ID
        }
        return StylishStoreState(
            favoriteStyleIds = favStyles,
            recentStyleIds = recents,
            favoriteSymbols = favSymbols,
            favoriteTemplates = favTemplates,
            activeKeyboardStyleId = resolvedActive,
            isLoaded = true
        )
    }

    private suspend fun editAndSync(transform: (MutablePreferences) -> Unit) {
        val version = mutationVersion.incrementAndGet()
        val updated = dataStore.edit { transform(it) }
        if (mutationVersion.get() == version) {
            _state.value = decode(updated)
        }
    }

    suspend fun toggleFavoriteStyle(styleId: String) {
        val current = _state.value.favoriteStyleIds
        val next = if (styleId in current) current - styleId else current + styleId
        _state.value = _state.value.copy(favoriteStyleIds = next)
        editAndSync { prefs ->
            val existing = prefs[KEY_FAV_STYLES] ?: setOf("bold_serif", "script", "si_kundaliya")
            prefs[KEY_FAV_STYLES] = if (styleId in existing) existing - styleId else existing + styleId
        }
    }

    suspend fun recordRecentStyle(styleId: String) {
        if (styleId == StylishTextEngine.STYLE_PLAIN_ID) return
        val next = (listOf(styleId) + _state.value.recentStyleIds.filter { it != styleId }).take(16)
        _state.value = _state.value.copy(recentStyleIds = next)
        editAndSync { prefs ->
            val existing = prefs[KEY_RECENT_STYLES]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            prefs[KEY_RECENT_STYLES] = (listOf(styleId) + existing.filter { it != styleId })
                .take(16)
                .joinToString(",")
        }
    }

    suspend fun toggleFavoriteSymbol(symbol: String) {
        val current = _state.value.favoriteSymbols
        val next = if (symbol in current) current - symbol else current + symbol
        _state.value = _state.value.copy(favoriteSymbols = next)
        editAndSync { prefs ->
            val existing = prefs[KEY_FAV_SYMBOLS] ?: setOf("✦", "♡", "෴")
            prefs[KEY_FAV_SYMBOLS] = if (symbol in existing) existing - symbol else existing + symbol
        }
    }

    suspend fun toggleFavoriteTemplate(templateText: String) {
        val current = _state.value.favoriteTemplates
        val next = if (templateText in current) current - templateText else current + templateText
        _state.value = _state.value.copy(favoriteTemplates = next)
        editAndSync { prefs ->
            val existing = prefs[KEY_FAV_TEMPLATES] ?: emptySet()
            prefs[KEY_FAV_TEMPLATES] = if (templateText in existing) existing - templateText else existing + templateText
        }
    }

    suspend fun setActiveKeyboardStyle(styleId: String) {
        val valid = if (styleId == StylishTextEngine.STYLE_PLAIN_ID ||
            StylishTextEngine.presetById(styleId)?.supportsLiveTyping == true
        ) {
            styleId
        } else {
            StylishTextEngine.STYLE_PLAIN_ID
        }
        val nextRecents = if (valid != StylishTextEngine.STYLE_PLAIN_ID) {
            (listOf(valid) + _state.value.recentStyleIds.filter { it != valid }).take(16)
        } else {
            _state.value.recentStyleIds
        }
        _state.value = _state.value.copy(
            activeKeyboardStyleId = valid,
            recentStyleIds = nextRecents
        )
        editAndSync { prefs ->
            prefs[KEY_ACTIVE_KEYBOARD_STYLE] = valid
            if (valid != StylishTextEngine.STYLE_PLAIN_ID) {
                val existing = prefs[KEY_RECENT_STYLES]
                    ?.split(",")
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()
                prefs[KEY_RECENT_STYLES] = (listOf(valid) + existing.filter { it != valid })
                    .take(16)
                    .joinToString(",")
            }
        }
    }

    companion object {
        private val KEY_FAV_STYLES = stringSetPreferencesKey("fav_stylish_ids")
        private val KEY_RECENT_STYLES = stringPreferencesKey("recent_stylish_ids")
        private val KEY_FAV_SYMBOLS = stringSetPreferencesKey("fav_symbols")
        private val KEY_FAV_TEMPLATES = stringSetPreferencesKey("fav_templates")
        private val KEY_ACTIVE_KEYBOARD_STYLE = stringPreferencesKey("active_keyboard_style_id")

        @Volatile
        private var instance: StylishStoreRepository? = null

        fun getInstance(context: Context): StylishStoreRepository {
            return instance ?: synchronized(this) {
                instance ?: StylishStoreRepository(context).also { instance = it }
            }
        }
    }
}

/**
 * Safe Android clipboard and system share helpers requiring zero permissions.
 */
object StylishClipboardHelper {

    fun copyText(context: Context, text: String, label: String = "Mathra Stylish Text"): Boolean {
        if (text.isEmpty()) return false
        return runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return false
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
            true
        }.getOrDefault(false)
    }

    fun shareText(context: Context, text: String): Boolean {
        if (text.isEmpty()) return false
        return runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, "Share stylish text").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}

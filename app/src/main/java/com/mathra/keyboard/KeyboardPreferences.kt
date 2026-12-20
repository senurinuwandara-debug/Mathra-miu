package com.mathra.keyboard

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only SharedPreferences store for non-sensitive keyboard configuration.
 * Never persists typed text, passwords, composing buffers, or user dictionary entries.
 */
class KeyboardPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    private fun readSettings(): KeyboardSettings {
        val themeId = prefs.getString(KEY_THEME_ID, ThemeManager.THEME_TEDDY_CREAM)
            ?: ThemeManager.THEME_TEDDY_CREAM
        val heightName = prefs.getString(KEY_HEIGHT, KeyboardHeightPreset.NORMAL.name)
        val heightPreset = runCatching {
            KeyboardHeightPreset.valueOf(heightName ?: KeyboardHeightPreset.NORMAL.name)
        }.getOrDefault(KeyboardHeightPreset.NORMAL)
        val heightPercent = prefs.getInt(KEY_HEIGHT_PERCENT, heightPreset.heightPercent)
            .coerceIn(85, 125)

        val langName = prefs.getString(KEY_LANGUAGE, KeyboardLanguage.ENGLISH.name)
        val defaultLanguage = runCatching {
            KeyboardLanguage.valueOf(langName ?: KeyboardLanguage.ENGLISH.name)
        }.getOrDefault(KeyboardLanguage.ENGLISH)

        return KeyboardSettings(
            themeId = if (ThemeManager.exists(themeId)) themeId else ThemeManager.THEME_TEDDY_CREAM,
            hapticFeedbackEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            keyPreviewPopupEnabled = prefs.getBoolean(KEY_POPUP, true),
            autoCapitalizeEnabled = prefs.getBoolean(KEY_AUTO_CAPS, true),
            suggestionsEnabled = prefs.getBoolean(KEY_SUGGESTIONS, true),
            autocorrectEnabled = prefs.getBoolean(KEY_AUTOCORRECT, true),
            spacebarSwipeLanguageEnabled = prefs.getBoolean(KEY_SPACE_SWIPE, true),
            showNumberRow = prefs.getBoolean(KEY_NUMBER_ROW, true),
            heightPreset = heightPreset,
            keyboardHeightPercent = heightPercent,
            defaultLanguage = defaultLanguage
        )
    }

    fun setThemeId(themeId: String) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
        _settings.value = _settings.value.copy(themeId = themeId)
    }

    fun setHapticFeedback(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.value = _settings.value.copy(hapticFeedbackEnabled = enabled)
    }

    fun setKeyPreviewPopup(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_POPUP, enabled).apply()
        _settings.value = _settings.value.copy(keyPreviewPopupEnabled = enabled)
    }

    fun setAutoCapitalize(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CAPS, enabled).apply()
        _settings.value = _settings.value.copy(autoCapitalizeEnabled = enabled)
    }

    fun setSuggestionsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SUGGESTIONS, enabled).apply()
        _settings.value = _settings.value.copy(suggestionsEnabled = enabled)
    }

    fun setAutocorrectEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTOCORRECT, enabled).apply()
        _settings.value = _settings.value.copy(autocorrectEnabled = enabled)
    }

    fun setSpacebarSwipeLanguageEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPACE_SWIPE, enabled).apply()
        _settings.value = _settings.value.copy(spacebarSwipeLanguageEnabled = enabled)
    }

    fun setShowNumberRow(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NUMBER_ROW, enabled).apply()
        _settings.value = _settings.value.copy(showNumberRow = enabled)
    }

    fun setHeightPreset(preset: KeyboardHeightPreset) {
        prefs.edit()
            .putString(KEY_HEIGHT, preset.name)
            .putInt(KEY_HEIGHT_PERCENT, preset.heightPercent)
            .apply()
        _settings.value = _settings.value.copy(
            heightPreset = preset,
            keyboardHeightPercent = preset.heightPercent
        )
    }

    fun setKeyboardHeightPercent(percent: Int) {
        val clamped = percent.coerceIn(85, 125)
        val nearestPreset = when {
            clamped <= 94 -> KeyboardHeightPreset.COMPACT
            clamped >= 108 -> KeyboardHeightPreset.TALL
            else -> KeyboardHeightPreset.NORMAL
        }
        prefs.edit()
            .putInt(KEY_HEIGHT_PERCENT, clamped)
            .putString(KEY_HEIGHT, nearestPreset.name)
            .apply()
        _settings.value = _settings.value.copy(
            keyboardHeightPercent = clamped,
            heightPreset = nearestPreset
        )
    }

    fun setDefaultLanguage(language: KeyboardLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        _settings.value = _settings.value.copy(defaultLanguage = language)
    }

    fun hasSeenWelcome(): Boolean = prefs.getBoolean(KEY_WELCOME_SEEN, false)

    fun markWelcomeSeen() {
        prefs.edit().putBoolean(KEY_WELCOME_SEEN, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "mathra_keyboard_prefs"
        private const val KEY_THEME_ID = "theme_id"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_POPUP = "popup_enabled"
        private const val KEY_AUTO_CAPS = "auto_caps_enabled"
        private const val KEY_SUGGESTIONS = "suggestions_enabled"
        private const val KEY_AUTOCORRECT = "autocorrect_enabled"
        private const val KEY_SPACE_SWIPE = "spacebar_swipe_language"
        private const val KEY_NUMBER_ROW = "show_number_row"
        private const val KEY_HEIGHT = "height_preset"
        private const val KEY_HEIGHT_PERCENT = "height_percent"
        private const val KEY_LANGUAGE = "default_language"
        private const val KEY_WELCOME_SEEN = "welcome_seen"

        @Volatile
        private var instance: KeyboardPreferences? = null

        fun getInstance(context: Context): KeyboardPreferences {
            return instance ?: synchronized(this) {
                instance ?: KeyboardPreferences(context).also { instance = it }
            }
        }
    }
}

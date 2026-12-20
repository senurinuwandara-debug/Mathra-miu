package com.mathra.keyboard.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mathra.keyboard.EditorContextInfo
import com.mathra.keyboard.EffectsSettings
import com.mathra.keyboard.EffectsStoreRepository
import com.mathra.keyboard.KeyPressEffectStyle
import com.mathra.keyboard.KeyboardActions
import com.mathra.keyboard.KeyboardBitmapCache
import com.mathra.keyboard.KeyboardHeightPreset
import com.mathra.keyboard.KeyboardInputTarget
import com.mathra.keyboard.KeyboardLanguage
import com.mathra.keyboard.KeyboardMode
import com.mathra.keyboard.KeyboardPreferences
import com.mathra.keyboard.KeyboardSettings
import com.mathra.keyboard.KeyboardSoundEngine
import com.mathra.keyboard.KeyboardSoundStyle
import com.mathra.keyboard.KeyboardThemePalette
import com.mathra.keyboard.RgbPreset
import com.mathra.keyboard.StylishClipboardHelper
import com.mathra.keyboard.StylishStoreRepository
import com.mathra.keyboard.StylishStoreState
import com.mathra.keyboard.StylishTextEngine
import com.mathra.keyboard.TeddyCharacter
import com.mathra.keyboard.ThemeAnimationType
import com.mathra.keyboard.ThemeStoreRepository
import com.mathra.keyboard.ThemeStoreState
import com.mathra.keyboard.VibrationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.mathra.keyboard.EmojiSkinTone
import com.mathra.keyboard.GifItem
import com.mathra.keyboard.RichContentHelper
import com.mathra.keyboard.SmartFeaturesRepository
import com.mathra.keyboard.SmartFeaturesState
import com.mathra.keyboard.StickerItem
import com.mathra.keyboard.ToolbarAction
import com.mathra.keyboard.VoiceLanguage
import com.mathra.keyboard.VoiceTypingController
import com.mathra.keyboard.VoiceTypingState

enum class AppDestination {
    DASHBOARD,
    THEME_STORE,
    STYLISH,
    PREVIEW,
    SETTINGS,
    EFFECTS,
    SMART_HUB,
    WELCOME,
    ABOUT,
    PRIVACY_POLICY,
    CUSTOM_EDITOR
}

class KeyboardDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = KeyboardPreferences.getInstance(application)
    val settings: StateFlow<KeyboardSettings> = preferences.settings

    private val themeStore = ThemeStoreRepository.getInstance(application)
    val themeStoreState: StateFlow<ThemeStoreState> = themeStore.state

    private val stylishStore = StylishStoreRepository.getInstance(application)
    val stylishState: StateFlow<StylishStoreState> = stylishStore.state

    private val effectsStore = EffectsStoreRepository.getInstance(application)
    val effectsState: StateFlow<EffectsSettings> = effectsStore.state

    private val smartStore = SmartFeaturesRepository.getInstance(application)
    val smartState: StateFlow<SmartFeaturesState> = smartStore.state

    private val voiceController = VoiceTypingController(application)
    val voiceState: StateFlow<VoiceTypingState> = voiceController.state

    private val soundEngine = KeyboardSoundEngine()

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.checkStatus(application))
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    private val _previewText = MutableStateFlow("Hello from Mathra! 🧸")
    val previewText: StateFlow<String> = _previewText.asStateFlow()

    private val _testInputText = MutableStateFlow("")
    val testInputText: StateFlow<String> = _testInputText.asStateFlow()

    private val _passwordTestText = MutableStateFlow("")
    val passwordTestText: StateFlow<String> = _passwordTestText.asStateFlow()

    private val _editorBaseTheme = MutableStateFlow<KeyboardThemePalette?>(null)
    val editorBaseTheme: StateFlow<KeyboardThemePalette?> = _editorBaseTheme.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val sandboxTarget = object : KeyboardInputTarget {
        private var composingLength = 0

        override fun commitText(text: CharSequence) {
            val base = if (composingLength > 0 && _previewText.value.length >= composingLength) {
                _previewText.value.dropLast(composingLength)
            } else {
                _previewText.value
            }
            composingLength = 0
            _previewText.value = base + text.toString()
        }

        override fun setComposingText(text: CharSequence) {
            val base = if (composingLength > 0 && _previewText.value.length >= composingLength) {
                _previewText.value.dropLast(composingLength)
            } else {
                _previewText.value
            }
            _previewText.value = base + text.toString()
            composingLength = text.length
        }

        override fun finishComposingText() {
            composingLength = 0
        }

        override fun deleteBackward() {
            composingLength = 0
            val current = _previewText.value
            if (current.isEmpty()) return
            val lastCodePointIndex = current.offsetByCodePoints(current.length, -1)
            _previewText.value = current.substring(0, lastCodePointIndex)
        }

        override fun replaceLastCharacters(count: Int, replacement: CharSequence) {
            composingLength = 0
            val current = _previewText.value
            val keep = (current.length - count).coerceAtLeast(0)
            _previewText.value = current.substring(0, keep) + replacement.toString()
        }

        override fun performEnter(editorContext: EditorContextInfo) {
            composingLength = 0
            _previewText.value = _previewText.value + "\n"
        }

        override fun getTextBeforeCursor(maxChars: Int): CharSequence {
            val current = _previewText.value
            return if (current.length <= maxChars) current else current.takeLast(maxChars)
        }
    }

    val previewActions = KeyboardActions(
        inputTarget = sandboxTarget,
        settingsProvider = { preferences.settings.value },
        smartFeaturesProvider = { smartStore.state.value },
        onWordCommitted = { word ->
            viewModelScope.launch { smartStore.recordWordUsed(word) }
        }
    )

    fun refreshImeStatus() {
        _imeStatus.value = ImeStatusHelper.checkStatus(getApplication())
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun updateTestInput(value: String) {
        _testInputText.value = value
    }

    fun clearTestInput() {
        _testInputText.value = ""
    }

    fun updatePasswordTest(value: String) {
        _passwordTestText.value = value
    }

    fun clearPreviewText() {
        _previewText.value = ""
        sandboxTarget.finishComposingText()
        previewActions.onStartInput(EditorContextInfo(isMultiline = true))
    }

    fun setTheme(themeId: String) {
        preferences.setThemeId(themeId)
        viewModelScope.launch {
            themeStore.applyTheme(themeId)
        }
    }

    fun downloadTheme(theme: KeyboardThemePalette) {
        viewModelScope.launch {
            val ok = themeStore.downloadTheme(theme)
            _statusMessage.value = if (ok) {
                "${theme.name} downloaded locally"
            } else {
                "Could not download ${theme.name}"
            }
        }
    }

    fun toggleFavorite(themeId: String) {
        viewModelScope.launch {
            themeStore.toggleFavorite(themeId)
        }
    }

    fun openCustomThemeEditor(baseTheme: KeyboardThemePalette?) {
        _editorBaseTheme.value = baseTheme ?: themeStore.state.value.activeTheme
    }

    fun saveCustomTheme(theme: KeyboardThemePalette, applyNow: Boolean) {
        viewModelScope.launch {
            val saved = themeStore.saveCustomTheme(theme)
            if (applyNow) {
                preferences.setThemeId(saved.id)
                themeStore.applyTheme(saved.id)
                _statusMessage.value = "${saved.name} saved & applied"
            } else {
                _statusMessage.value = "${saved.name} saved to My Themes"
            }
        }
    }

    fun renameCustomTheme(themeId: String, newName: String) {
        viewModelScope.launch {
            themeStore.renameCustomTheme(themeId, newName)
            _statusMessage.value = "Renamed theme"
        }
    }

    fun duplicateCustomTheme(theme: KeyboardThemePalette) {
        viewModelScope.launch {
            val copy = themeStore.duplicateCustomTheme(theme)
            _statusMessage.value = "Created ${copy.name}"
        }
    }

    fun deleteCustomTheme(themeId: String) {
        viewModelScope.launch {
            themeStore.deleteCustomTheme(themeId)
            _statusMessage.value = "Custom theme deleted"
        }
    }

    suspend fun saveBackgroundPhoto(uri: Uri): String? {
        return themeStore.compressAndSaveBackgroundPhoto(uri)
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { themeStore.setAnimationsEnabled(enabled) }
    }

    fun setBatterySaverMode(enabled: Boolean) {
        viewModelScope.launch { themeStore.setBatterySaverMode(enabled) }
    }

    fun setAnimationSpeed(speed: Float) {
        viewModelScope.launch { themeStore.setAnimationSpeed(speed) }
    }

    fun setAnimationIntensity(intensity: Float) {
        viewModelScope.launch { themeStore.setAnimationIntensity(intensity) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        preferences.setHapticFeedback(enabled)
    }

    fun setKeyPreviewPopup(enabled: Boolean) {
        preferences.setKeyPreviewPopup(enabled)
    }

    fun setAutoCapitalize(enabled: Boolean) {
        preferences.setAutoCapitalize(enabled)
    }

    fun setSuggestionsEnabled(enabled: Boolean) {
        preferences.setSuggestionsEnabled(enabled)
    }

    fun setAutocorrectEnabled(enabled: Boolean) {
        preferences.setAutocorrectEnabled(enabled)
    }

    fun setSpacebarSwipeLanguageEnabled(enabled: Boolean) {
        preferences.setSpacebarSwipeLanguageEnabled(enabled)
    }

    fun setShowNumberRow(enabled: Boolean) {
        preferences.setShowNumberRow(enabled)
    }

    fun setHeightPreset(preset: KeyboardHeightPreset) {
        preferences.setHeightPreset(preset)
    }

    fun setKeyboardHeightPercent(percent: Int) {
        preferences.setKeyboardHeightPercent(percent)
    }

    fun setDefaultLanguage(language: KeyboardLanguage) {
        preferences.setDefaultLanguage(language)
        previewActions.onSetLanguage(language)
    }

    fun copyStylishText(text: String) {
        val ok = StylishClipboardHelper.copyText(getApplication(), text)
        _statusMessage.value = if (ok) "Copied to clipboard ✓" else "Nothing to copy"
    }

    fun shareStylishText(text: String) {
        val ok = StylishClipboardHelper.shareText(getApplication(), text)
        if (!ok) _statusMessage.value = "Could not open share sheet"
    }

    fun toggleFavoriteStylishStyle(styleId: String) {
        viewModelScope.launch { stylishStore.toggleFavoriteStyle(styleId) }
    }

    fun recordRecentStylishStyle(styleId: String) {
        viewModelScope.launch { stylishStore.recordRecentStyle(styleId) }
    }

    fun toggleFavoriteSymbol(symbol: String) {
        viewModelScope.launch {
            val wasFav = symbol in stylishStore.state.value.favoriteSymbols
            stylishStore.toggleFavoriteSymbol(symbol)
            _statusMessage.value = if (wasFav) "Removed from favorite symbols" else "Saved symbol to favorites"
        }
    }

    fun toggleFavoriteTemplate(template: String) {
        viewModelScope.launch { stylishStore.toggleFavoriteTemplate(template) }
    }

    fun setActiveKeyboardStylishStyle(styleId: String) {
        previewActions.onSelectStylishStyle(styleId)
        viewModelScope.launch {
            stylishStore.setActiveKeyboardStyle(styleId)
            _statusMessage.value = if (styleId == StylishTextEngine.STYLE_PLAIN_ID) {
                "Keyboard returned to normal typing"
            } else {
                val name = StylishTextEngine.presetById(styleId)?.name ?: "Stylish mode"
                "$name active for live English typing"
            }
        }
    }

    // Phase 05 Effects & Animation Studio controls
    fun setFxAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            effectsStore.setAnimationsEnabled(enabled)
            themeStore.setAnimationsEnabled(enabled)
        }
    }

    fun setFxBatterySaverMode(enabled: Boolean) {
        viewModelScope.launch {
            effectsStore.setBatterySaverMode(enabled)
            themeStore.setBatterySaverMode(enabled)
        }
    }

    fun setFxAnimationSpeed(speed: Float) {
        viewModelScope.launch {
            effectsStore.setAnimationSpeed(speed)
            themeStore.setAnimationSpeed(speed)
        }
    }

    fun setFxAnimationIntensity(intensity: Float) {
        viewModelScope.launch {
            effectsStore.setAnimationIntensity(intensity)
            themeStore.setAnimationIntensity(intensity)
        }
    }

    fun setFxParticleCount(count: Int) {
        viewModelScope.launch { effectsStore.setParticleCount(count) }
    }

    fun setFxKeyEffectStyle(style: KeyPressEffectStyle) {
        viewModelScope.launch { effectsStore.setKeyEffectStyle(style) }
    }

    fun setFxBackgroundOverride(type: ThemeAnimationType?) {
        viewModelScope.launch { effectsStore.setBackgroundOverride(type) }
    }

    fun setFxTeddyCharacter(character: TeddyCharacter) {
        viewModelScope.launch { effectsStore.setTeddyCharacter(character) }
    }

    fun setFxTeddyShowBackground(show: Boolean) {
        viewModelScope.launch { effectsStore.setTeddyShowBackground(show) }
    }

    fun setFxRgbPreset(preset: RgbPreset) {
        viewModelScope.launch { effectsStore.setRgbPreset(preset) }
    }

    fun setFxRgbSpeed(speed: Float) {
        viewModelScope.launch { effectsStore.setRgbSpeed(speed) }
    }

    fun setFxRgbBrightness(brightness: Float) {
        viewModelScope.launch { effectsStore.setRgbBrightness(brightness) }
    }

    fun setFxSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { effectsStore.setSoundEnabled(enabled) }
    }

    fun setFxSoundStyle(style: KeyboardSoundStyle) {
        viewModelScope.launch { effectsStore.setSoundStyle(style) }
    }

    fun setFxSoundVolume(volume: Float) {
        viewModelScope.launch { effectsStore.setSoundVolume(volume) }
    }

    fun previewSound(style: KeyboardSoundStyle) {
        val current = effectsStore.state.value
        soundEngine.playKeySound(
            style = style,
            volume = current.soundVolume.coerceAtLeast(0.35f),
            enabled = true
        )
    }

    fun playActiveKeySound() {
        val current = effectsStore.state.value
        soundEngine.playKeySound(
            style = current.soundStyle,
            volume = current.soundVolume,
            enabled = current.soundEnabled
        )
    }

    fun setFxVibrationMode(mode: VibrationMode) {
        viewModelScope.launch { effectsStore.setVibrationMode(mode) }
        preferences.setHapticFeedback(mode != VibrationMode.OFF)
    }

    fun setFxVibrationIntensity(intensity: Float) {
        viewModelScope.launch { effectsStore.setVibrationIntensity(intensity) }
    }

    // Phase 06 Smart Features actions
    fun hasMicPermission(): Boolean = voiceController.hasMicPermission()

    fun recordEmojiUsed(emoji: String) {
        viewModelScope.launch { smartStore.recordEmojiUsed(emoji) }
    }

    fun toggleFavoriteEmoji(emoji: String) {
        viewModelScope.launch { smartStore.toggleFavoriteEmoji(emoji) }
    }

    fun setSkinTone(tone: EmojiSkinTone) {
        viewModelScope.launch { smartStore.setSelectedSkinTone(tone) }
    }

    fun onPreviewStickerSelected(sticker: StickerItem) {
        viewModelScope.launch { smartStore.recordStickerUsed(sticker.id) }
        val result = RichContentHelper.insertSticker(
            context = getApplication(),
            sticker = sticker,
            inputConnection = null,
            editorInfo = null
        )
        _statusMessage.value = when (result) {
            com.mathra.keyboard.RichInsertResult.SHARED_VIA_INTENT -> "Opened share sheet for ${sticker.label}"
            com.mathra.keyboard.RichInsertResult.COMMITTED_DIRECTLY -> "Inserted ${sticker.label}"
            com.mathra.keyboard.RichInsertResult.FAILED -> "Could not share sticker"
        }
    }

    fun toggleFavoriteSticker(stickerId: String) {
        viewModelScope.launch { smartStore.toggleFavoriteSticker(stickerId) }
    }

    fun setOnlineGifEnabled(enabled: Boolean) {
        viewModelScope.launch { smartStore.setOnlineGifEnabled(enabled) }
    }

    fun shareGif(gif: GifItem) {
        viewModelScope.launch { smartStore.recordGifUsed(gif) }
        RichContentHelper.shareGifUrl(getApplication(), gif)
    }

    fun toggleFavoriteGif(gif: GifItem) {
        viewModelScope.launch { smartStore.toggleFavoriteGif(gif) }
    }

    fun saveClipboardEntry(text: String) {
        viewModelScope.launch {
            val saved = smartStore.saveClipboardEntry(text)
            if (saved) _statusMessage.value = "Saved to local clipboard"
        }
    }

    fun togglePinClipboard(id: String) {
        viewModelScope.launch { smartStore.togglePinClipboard(id) }
    }

    fun toggleFavoriteClipboard(id: String) {
        viewModelScope.launch { smartStore.toggleFavoriteClipboard(id) }
    }

    fun deleteClipboardEntry(id: String) {
        viewModelScope.launch { smartStore.deleteClipboardEntry(id) }
    }

    fun clearClipboard() {
        viewModelScope.launch { smartStore.clearClipboardHistory(keepPinned = true) }
    }

    fun setClipboardHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { smartStore.setClipboardHistoryEnabled(enabled) }
    }

    fun addOrUpdateShortcut(id: String?, trigger: String, expansion: String, isSinhala: Boolean) {
        viewModelScope.launch {
            val ok = smartStore.addOrUpdateShortcut(id, trigger, expansion, isSinhala)
            if (ok) _statusMessage.value = "Shortcut \"$trigger\" saved"
        }
    }

    fun deleteShortcut(id: String) {
        viewModelScope.launch { smartStore.deleteShortcut(id) }
    }

    fun addPersonalWord(word: String) {
        viewModelScope.launch {
            val ok = smartStore.addPersonalWord(word)
            if (ok) _statusMessage.value = "Added \"$word\" to dictionary"
        }
    }

    fun removePersonalWord(word: String) {
        viewModelScope.launch { smartStore.removePersonalWord(word) }
    }

    fun clearLearnedWords() {
        viewModelScope.launch {
            smartStore.clearLearnedWords()
            _statusMessage.value = "Cleared personal & learned words"
        }
    }

    fun toggleToolbarAction(action: ToolbarAction) {
        viewModelScope.launch { smartStore.toggleToolbarAction(action) }
    }

    fun moveToolbarAction(action: ToolbarAction, moveEarlier: Boolean) {
        viewModelScope.launch { smartStore.moveToolbarAction(action, moveEarlier) }
    }

    fun resetToolbar() {
        viewModelScope.launch { smartStore.resetToolbar() }
    }

    fun setVoiceLanguage(language: VoiceLanguage) {
        voiceController.setLanguage(language)
        viewModelScope.launch { smartStore.setVoiceLanguage(language) }
    }

    fun startVoiceListening() {
        voiceController.startListening(smartStore.state.value.voiceLanguage)
    }

    fun stopVoiceListening() {
        voiceController.stopListening()
    }

    fun clearVoicePreview() {
        voiceController.clearPreview()
    }

    fun hasSeenWelcome(): Boolean = preferences.hasSeenWelcome()

    fun markWelcomeSeen() {
        preferences.markWelcomeSeen()
    }

    fun clearAllLocalUserData() {
        viewModelScope.launch {
            smartStore.clearClipboardHistory(keepPinned = false)
            smartStore.clearLearnedWords()
            KeyboardBitmapCache.clear()
            _statusMessage.value = "Cleared saved clipboard, dictionary & learned words"
        }
    }

    override fun onCleared() {
        voiceController.destroy()
        soundEngine.release()
        super.onCleared()
    }

    fun switchPreviewMode(mode: KeyboardMode) {
        when (mode) {
            KeyboardMode.ENGLISH -> previewActions.onSetLanguage(KeyboardLanguage.ENGLISH)
            KeyboardMode.SINHALA -> previewActions.onSetLanguage(KeyboardLanguage.SINHALA)
            KeyboardMode.SINHALA_PHONETIC -> previewActions.onSetLanguage(KeyboardLanguage.SINHALA_PHONETIC)
            else -> previewActions.onModeSwitch(mode)
        }
    }
}

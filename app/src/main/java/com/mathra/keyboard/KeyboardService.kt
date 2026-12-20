package com.mathra.keyboard

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real Android InputMethodService for Mathra Keyboard.
 * Integrates Phases 01–06: EN/Sinhala/Singlish, Live Themes, Stylish Text, Live FX/Sound/Teddy,
 * Advanced Emoji, Rich-Content Stickers (commitContent w/ share fallback), Optional GIF search,
 * Explicit Voice Typing (en-US / si-LK), Manual Clipboard Manager, Shortcuts & Customizable Toolbar.
 */
class KeyboardService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val viewModelStore: ViewModelStore = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var preferences: KeyboardPreferences
    private lateinit var themeStore: ThemeStoreRepository
    private lateinit var stylishStore: StylishStoreRepository
    private lateinit var effectsStore: EffectsStoreRepository
    private lateinit var smartStore: SmartFeaturesRepository
    private lateinit var soundEngine: KeyboardSoundEngine
    private lateinit var voiceController: VoiceTypingController
    private lateinit var keyboardActions: KeyboardActions
    private var isKeyboardVisible by mutableStateOf(false)

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        preferences = KeyboardPreferences.getInstance(this)
        themeStore = ThemeStoreRepository.getInstance(this)
        stylishStore = StylishStoreRepository.getInstance(this)
        effectsStore = EffectsStoreRepository.getInstance(this)
        smartStore = SmartFeaturesRepository.getInstance(this)
        soundEngine = KeyboardSoundEngine()
        voiceController = VoiceTypingController(this)
        keyboardActions = KeyboardActions(
            inputTarget = InputConnectionTarget { currentInputConnection },
            settingsProvider = { preferences.settings.value },
            smartFeaturesProvider = { smartStore.state.value },
            onWordCommitted = { word ->
                serviceScope.launch { smartStore.recordWordUsed(word) }
            },
            onHideKeyboard = { requestHideSelf(0) }
        )
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@KeyboardService)
            setViewTreeViewModelStoreOwner(this@KeyboardService)
            setViewTreeSavedStateRegistryOwner(this@KeyboardService)
            setContent {
                val settings by preferences.settings.collectAsState()
                val themeState by themeStore.state.collectAsState()
                val stylishState by stylishStore.state.collectAsState()
                val effectsState by effectsStore.state.collectAsState()
                val smartState by smartStore.state.collectAsState()
                val voiceState by voiceController.state.collectAsState()
                val uiState by keyboardActions.state.collectAsState()
                val scope = rememberCoroutineScope()
                val theme = themeState.activeTheme

                LaunchedEffect(stylishState.activeKeyboardStyleId, uiState.editorContext.shouldDisableLearning) {
                    if (!uiState.editorContext.shouldDisableLearning &&
                        uiState.activeStylishStyleId != stylishState.activeKeyboardStyleId
                    ) {
                        keyboardActions.onSelectStylishStyle(stylishState.activeKeyboardStyleId)
                    }
                }

                KeyboardView(
                    uiState = uiState,
                    settings = settings,
                    theme = theme,
                    actions = keyboardActions,
                    applyNavigationBarPadding = true,
                    showHideButton = true,
                    animationsEnabled = effectsState.animationsEnabled && themeState.animationsEnabled,
                    batterySaverMode = effectsState.batterySaverMode || themeState.batterySaverMode,
                    animationSpeed = effectsState.animationSpeed,
                    animationIntensity = effectsState.animationIntensity,
                    effectsSettings = effectsState,
                    smartState = smartState,
                    voiceState = voiceState,
                    isKeyboardVisible = isKeyboardVisible,
                    onKeySound = {
                        soundEngine.playKeySound(
                            style = effectsState.soundStyle,
                            volume = effectsState.soundVolume,
                            enabled = effectsState.soundEnabled
                        )
                    },
                    stylishFavoriteIds = stylishState.favoriteStyleIds,
                    onStylishStyleSelected = { styleId ->
                        scope.launch { stylishStore.setActiveKeyboardStyle(styleId) }
                    },
                    onCopyStylishText = { text ->
                        StylishClipboardHelper.copyText(this@KeyboardService, text)
                    },
                    onEmojiUsed = { emoji ->
                        scope.launch { smartStore.recordEmojiUsed(emoji) }
                    },
                    onToggleFavoriteEmoji = { emoji ->
                        scope.launch { smartStore.toggleFavoriteEmoji(emoji) }
                    },
                    onSelectSkinTone = { tone ->
                        scope.launch { smartStore.setSelectedSkinTone(tone) }
                    },
                    onSelectSticker = { sticker ->
                        scope.launch { smartStore.recordStickerUsed(sticker.id) }
                        RichContentHelper.insertSticker(
                            context = this@KeyboardService,
                            sticker = sticker,
                            inputConnection = currentInputConnection,
                            editorInfo = currentInputEditorInfo
                        )
                    },
                    onToggleFavoriteSticker = { stickerId ->
                        scope.launch { smartStore.toggleFavoriteSticker(stickerId) }
                    },
                    onToggleOnlineGif = { enabled ->
                        scope.launch { smartStore.setOnlineGifEnabled(enabled) }
                    },
                    onShareGif = { gif ->
                        scope.launch { smartStore.recordGifUsed(gif) }
                        RichContentHelper.shareGifUrl(this@KeyboardService, gif)
                    },
                    onToggleFavoriteGif = { gif ->
                        scope.launch { smartStore.toggleFavoriteGif(gif) }
                    },
                    onSaveClipboardEntry = { text ->
                        scope.launch { smartStore.saveClipboardEntry(text) }
                    },
                    onTogglePinClipboard = { id ->
                        scope.launch { smartStore.togglePinClipboard(id) }
                    },
                    onToggleFavoriteClipboard = { id ->
                        scope.launch { smartStore.toggleFavoriteClipboard(id) }
                    },
                    onDeleteClipboardEntry = { id ->
                        scope.launch { smartStore.deleteClipboardEntry(id) }
                    },
                    onClearClipboard = {
                        scope.launch { smartStore.clearClipboardHistory(keepPinned = true) }
                    },
                    onSelectVoiceLanguage = { lang ->
                        voiceController.setLanguage(lang)
                        scope.launch { smartStore.setVoiceLanguage(lang) }
                    },
                    onStartVoice = {
                        voiceController.startListening(smartState.voiceLanguage)
                    },
                    onStopVoice = {
                        voiceController.stopListening()
                    },
                    onRequestMicPermission = {
                        openMainApp(destination = "SMART_HUB", requestMicPermission = true)
                    },
                    onClearVoicePreview = { voiceController.clearPreview() },
                    onOpenThemes = { openMainApp(destination = "THEME_STORE") },
                    onOpenSettings = { openMainApp(destination = "SETTINGS") }
                )
            }
        }
    }

    private fun openMainApp(destination: String, requestMicPermission: Boolean = false) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(MainActivity.EXTRA_OPEN_DESTINATION, destination)
            putExtra(MainActivity.EXTRA_REQUEST_MIC_PERMISSION, requestMicPermission)
        }
        startActivity(intent)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        val editorContext = EditorContextInfo.fromEditorInfo(attribute)
        keyboardActions.onStartInput(editorContext)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isKeyboardVisible = true
        if (lifecycleRegistry.currentState != Lifecycle.State.RESUMED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        val editorContext = EditorContextInfo.fromEditorInfo(info)
        keyboardActions.onStartInput(editorContext)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        isKeyboardVisible = false
        voiceController.stopListening()
        keyboardActions.onFinishInput()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_BACKGROUND || level == TRIM_MEMORY_RUNNING_CRITICAL) {
            KeyboardBitmapCache.clear()
        }
    }

    override fun onDestroy() {
        isKeyboardVisible = false
        voiceController.destroy()
        soundEngine.release()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        viewModelStore.clear()
        super.onDestroy()
    }
}

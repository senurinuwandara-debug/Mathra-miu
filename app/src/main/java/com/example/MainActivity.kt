package com.example

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MathraKeyboardTheme
import com.mathra.keyboard.ui.AppDestination
import com.mathra.keyboard.ui.CustomThemeEditorScreen
import com.mathra.keyboard.ui.DashboardScreen
import com.mathra.keyboard.ui.EffectsSettingsScreen
import com.mathra.keyboard.ui.ImeStatusHelper
import com.mathra.keyboard.ui.KeyboardDashboardViewModel
import com.mathra.keyboard.ui.PreviewScreen
import com.mathra.keyboard.ui.SettingsScreen
import com.mathra.keyboard.ui.StylishStudioScreen
import com.mathra.keyboard.ui.ThemeStoreScreen

import com.mathra.keyboard.ui.AboutScreen
import com.mathra.keyboard.ui.MathraSplashOverlay
import com.mathra.keyboard.ui.PrivacyPolicyScreen
import com.mathra.keyboard.ui.SmartHubScreen
import com.mathra.keyboard.ui.WelcomeScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: KeyboardDashboardViewModel by viewModels()
    private var initialDest by mutableStateOf<String?>(null)
    private var shouldRequestMic by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        parseIntent(intent)
        setContent {
            MathraKeyboardTheme {
                MathraAppRoot(
                    viewModel = viewModel,
                    initialDestinationExtra = initialDest,
                    requestMicOnLaunch = shouldRequestMic,
                    onConsumeIntentExtras = {
                        initialDest = null
                        shouldRequestMic = false
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        parseIntent(intent)
    }

    private fun parseIntent(intent: Intent?) {
        initialDest = intent?.getStringExtra(EXTRA_OPEN_DESTINATION)
        shouldRequestMic = intent?.getBooleanExtra(EXTRA_REQUEST_MIC_PERMISSION, false) == true
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshImeStatus()
    }

    companion object {
        const val EXTRA_OPEN_DESTINATION = "extra_open_destination"
        const val EXTRA_REQUEST_MIC_PERMISSION = "extra_request_mic_permission"
    }
}

@Composable
private fun MathraAppRoot(
    viewModel: KeyboardDashboardViewModel,
    initialDestinationExtra: String? = null,
    requestMicOnLaunch: Boolean = false,
    onConsumeIntentExtras: () -> Unit = {}
) {
    val context = LocalContext.current
    var destination by rememberSaveable {
        mutableStateOf(
            if (viewModel.hasSeenWelcome()) AppDestination.DASHBOARD else AppDestination.WELCOME
        )
    }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(600L)
        showSplash = false
    }
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val themeStoreState by viewModel.themeStoreState.collectAsStateWithLifecycle()
    val stylishState by viewModel.stylishState.collectAsStateWithLifecycle()
    val effectsState by viewModel.effectsState.collectAsStateWithLifecycle()
    val smartState by viewModel.smartState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val previewText by viewModel.previewText.collectAsStateWithLifecycle()
    val testInputText by viewModel.testInputText.collectAsStateWithLifecycle()
    val passwordTestText by viewModel.passwordTestText.collectAsStateWithLifecycle()
    val editorBaseTheme by viewModel.editorBaseTheme.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var hasMicPermission by remember { mutableStateOf(viewModel.hasMicPermission()) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
    }

    LaunchedEffect(initialDestinationExtra, requestMicOnLaunch) {
        if (initialDestinationExtra != null) {
            runCatching { AppDestination.valueOf(initialDestinationExtra) }
                .getOrNull()?.let { destination = it }
        }
        if (requestMicOnLaunch && !viewModel.hasMicPermission()) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        if (initialDestinationExtra != null || requestMicOnLaunch) {
            onConsumeIntentExtras()
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val openEnableSettings = { ImeStatusHelper.openEnableKeyboardSettings(context) }
    val showPicker = { ImeStatusHelper.showKeyboardPicker(context) }
    val hideNavChrome = destination == AppDestination.CUSTOM_EDITOR ||
        destination == AppDestination.EFFECTS ||
        destination == AppDestination.SMART_HUB ||
        destination == AppDestination.WELCOME ||
        destination == AppDestination.ABOUT ||
        destination == AppDestination.PRIVACY_POLICY

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && !hideNavChrome) {
                    MathraBottomBar(
                        current = destination,
                        onSelect = { destination = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = if (useRail || hideNavChrome) innerPadding.calculateBottomPadding() else 0.dp
                    )
            ) {
                if (useRail && !hideNavChrome) {
                    MathraNavRail(
                        current = destination,
                        onSelect = { destination = it },
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                val screenContentPadding = PaddingValues(
                    bottom = if (useRail || hideNavChrome) 0.dp else innerPadding.calculateBottomPadding()
                )

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = destination, label = "destination_fade") { target ->
                        when (target) {
                            AppDestination.DASHBOARD -> DashboardScreen(
                                settings = settings.copy(themeId = themeStoreState.selectedThemeId),
                                imeStatus = imeStatus,
                                testInputText = testInputText,
                                passwordTestText = passwordTestText,
                                onTestInputChange = viewModel::updateTestInput,
                                onClearTestInput = viewModel::clearTestInput,
                                onPasswordTestChange = viewModel::updatePasswordTest,
                                onEnableKeyboard = openEnableSettings,
                                onSelectDefaultKeyboard = showPicker,
                                onSelectTheme = viewModel::setTheme,
                                onOpenPreview = { destination = AppDestination.THEME_STORE },
                                onOpenSettings = { destination = AppDestination.SETTINGS },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.THEME_STORE -> ThemeStoreScreen(
                                themeStoreState = themeStoreState,
                                settings = settings,
                                previewActions = viewModel.previewActions,
                                onApplyTheme = viewModel::setTheme,
                                onDownloadTheme = viewModel::downloadTheme,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenEditor = { base ->
                                    viewModel.openCustomThemeEditor(base)
                                    destination = AppDestination.CUSTOM_EDITOR
                                },
                                onRenameCustomTheme = viewModel::renameCustomTheme,
                                onDuplicateCustomTheme = viewModel::duplicateCustomTheme,
                                onDeleteCustomTheme = viewModel::deleteCustomTheme,
                                onBack = { destination = AppDestination.DASHBOARD },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.CUSTOM_EDITOR -> CustomThemeEditorScreen(
                                initialTheme = editorBaseTheme ?: themeStoreState.activeTheme,
                                settings = settings,
                                themeStoreState = themeStoreState,
                                previewActions = viewModel.previewActions,
                                onPickAndSavePhoto = viewModel::saveBackgroundPhoto,
                                onSaveTheme = viewModel::saveCustomTheme,
                                onBack = { destination = AppDestination.THEME_STORE },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.STYLISH -> StylishStudioScreen(
                                stylishState = stylishState,
                                onCopyText = viewModel::copyStylishText,
                                onShareText = viewModel::shareStylishText,
                                onToggleFavoriteStyle = viewModel::toggleFavoriteStylishStyle,
                                onToggleFavoriteSymbol = viewModel::toggleFavoriteSymbol,
                                onToggleFavoriteTemplate = viewModel::toggleFavoriteTemplate,
                                onSelectKeyboardStyle = viewModel::setActiveKeyboardStylishStyle,
                                onRecordRecentStyle = viewModel::recordRecentStylishStyle,
                                onBack = { destination = AppDestination.DASHBOARD },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.PREVIEW -> PreviewScreen(
                                previewText = previewText,
                                settings = settings,
                                themeStoreState = themeStoreState,
                                stylishState = stylishState,
                                effectsState = effectsState,
                                smartState = smartState,
                                voiceState = voiceState,
                                actions = viewModel.previewActions,
                                onClearText = viewModel::clearPreviewText,
                                onSelectTheme = viewModel::setTheme,
                                onSwitchMode = viewModel::switchPreviewMode,
                                onSelectStylishStyle = viewModel::setActiveKeyboardStylishStyle,
                                onCopyStylishText = { text ->
                                    viewModel.copyStylishText(text)
                                    text.isNotEmpty()
                                },
                                onKeySound = viewModel::playActiveKeySound,
                                onOpenThemeStore = { destination = AppDestination.THEME_STORE },
                                onOpenSettings = { destination = AppDestination.SETTINGS },
                                onEmojiUsed = viewModel::recordEmojiUsed,
                                onToggleFavoriteEmoji = viewModel::toggleFavoriteEmoji,
                                onSelectSkinTone = viewModel::setSkinTone,
                                onSelectSticker = viewModel::onPreviewStickerSelected,
                                onToggleFavoriteSticker = viewModel::toggleFavoriteSticker,
                                onToggleOnlineGif = viewModel::setOnlineGifEnabled,
                                onShareGif = viewModel::shareGif,
                                onToggleFavoriteGif = viewModel::toggleFavoriteGif,
                                onSaveClipboardEntry = viewModel::saveClipboardEntry,
                                onTogglePinClipboard = viewModel::togglePinClipboard,
                                onToggleFavoriteClipboard = viewModel::toggleFavoriteClipboard,
                                onDeleteClipboardEntry = viewModel::deleteClipboardEntry,
                                onClearClipboard = viewModel::clearClipboard,
                                onSelectVoiceLanguage = viewModel::setVoiceLanguage,
                                onStartVoice = viewModel::startVoiceListening,
                                onStopVoice = viewModel::stopVoiceListening,
                                onRequestMicPermission = {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                onClearVoicePreview = viewModel::clearVoicePreview,
                                onBack = { destination = AppDestination.DASHBOARD },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.EFFECTS -> EffectsSettingsScreen(
                                effects = effectsState,
                                theme = themeStoreState.activeTheme,
                                onToggleAnimations = viewModel::setFxAnimationsEnabled,
                                onToggleBatterySaver = viewModel::setFxBatterySaverMode,
                                onChangeSpeed = viewModel::setFxAnimationSpeed,
                                onChangeIntensity = viewModel::setFxAnimationIntensity,
                                onChangeParticleCount = viewModel::setFxParticleCount,
                                onSelectKeyEffect = viewModel::setFxKeyEffectStyle,
                                onSelectBgOverride = viewModel::setFxBackgroundOverride,
                                onSelectTeddyCharacter = viewModel::setFxTeddyCharacter,
                                onToggleTeddyBg = viewModel::setFxTeddyShowBackground,
                                onSelectRgbPreset = viewModel::setFxRgbPreset,
                                onChangeRgbSpeed = viewModel::setFxRgbSpeed,
                                onChangeRgbBrightness = viewModel::setFxRgbBrightness,
                                onToggleSound = viewModel::setFxSoundEnabled,
                                onSelectSoundStyle = viewModel::setFxSoundStyle,
                                onChangeSoundVolume = viewModel::setFxSoundVolume,
                                onPreviewSound = viewModel::previewSound,
                                onSelectVibrationMode = viewModel::setFxVibrationMode,
                                onChangeVibrationIntensity = viewModel::setFxVibrationIntensity,
                                onBack = { destination = AppDestination.SETTINGS },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.SMART_HUB -> SmartHubScreen(
                                smartState = smartState,
                                hasMicPermission = hasMicPermission,
                                onRequestMicPermission = {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                onAddOrUpdateShortcut = viewModel::addOrUpdateShortcut,
                                onDeleteShortcut = viewModel::deleteShortcut,
                                onAddPersonalWord = viewModel::addPersonalWord,
                                onRemovePersonalWord = viewModel::removePersonalWord,
                                onClearLearnedWords = viewModel::clearLearnedWords,
                                onSaveClipboardText = viewModel::saveClipboardEntry,
                                onTogglePinClipboard = viewModel::togglePinClipboard,
                                onToggleFavoriteClipboard = viewModel::toggleFavoriteClipboard,
                                onDeleteClipboard = viewModel::deleteClipboardEntry,
                                onClearClipboard = viewModel::clearClipboard,
                                onToggleClipboardHistory = viewModel::setClipboardHistoryEnabled,
                                onToggleToolbarAction = viewModel::toggleToolbarAction,
                                onMoveToolbarAction = viewModel::moveToolbarAction,
                                onResetToolbar = viewModel::resetToolbar,
                                onSelectVoiceLanguage = viewModel::setVoiceLanguage,
                                onToggleOnlineGif = viewModel::setOnlineGifEnabled,
                                onBack = { destination = AppDestination.SETTINGS },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.WELCOME -> WelcomeScreen(
                                onEnableKeyboard = openEnableSettings,
                                onContinueToApp = {
                                    viewModel.markWelcomeSeen()
                                    destination = AppDestination.DASHBOARD
                                },
                                onOpenPrivacyPolicy = { destination = AppDestination.PRIVACY_POLICY },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.ABOUT -> AboutScreen(
                                onOpenWelcome = { destination = AppDestination.WELCOME },
                                onOpenPrivacyPolicy = { destination = AppDestination.PRIVACY_POLICY },
                                onBack = { destination = AppDestination.SETTINGS },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.PRIVACY_POLICY -> PrivacyPolicyScreen(
                                onClearLocalUserData = viewModel::clearAllLocalUserData,
                                onBack = {
                                    destination = if (viewModel.hasSeenWelcome()) AppDestination.SETTINGS else AppDestination.WELCOME
                                },
                                contentPadding = screenContentPadding
                            )

                            AppDestination.SETTINGS -> SettingsScreen(
                                settings = settings,
                                themeStoreState = themeStoreState,
                                onSelectTheme = viewModel::setTheme,
                                onOpenThemeStore = { destination = AppDestination.THEME_STORE },
                                onOpenEffectsStudio = { destination = AppDestination.EFFECTS },
                                onOpenSmartHub = { destination = AppDestination.SMART_HUB },
                                onOpenAbout = { destination = AppDestination.ABOUT },
                                onOpenPrivacyPolicy = { destination = AppDestination.PRIVACY_POLICY },
                                onToggleAnimations = viewModel::setFxAnimationsEnabled,
                                onToggleBatterySaver = viewModel::setFxBatterySaverMode,
                                onChangeAnimationSpeed = viewModel::setFxAnimationSpeed,
                                onChangeAnimationIntensity = viewModel::setFxAnimationIntensity,
                                onToggleSuggestions = viewModel::setSuggestionsEnabled,
                                onToggleAutocorrect = viewModel::setAutocorrectEnabled,
                                onToggleSpacebarSwipe = viewModel::setSpacebarSwipeLanguageEnabled,
                                onToggleHaptics = viewModel::setHapticFeedback,
                                onTogglePopup = viewModel::setKeyPreviewPopup,
                                onToggleAutoCaps = viewModel::setAutoCapitalize,
                                onToggleNumberRow = viewModel::setShowNumberRow,
                                onSelectHeight = viewModel::setHeightPreset,
                                onChangeHeightPercent = viewModel::setKeyboardHeightPercent,
                                onSelectDefaultLanguage = viewModel::setDefaultLanguage,
                                onEnableKeyboard = openEnableSettings,
                                onSelectDefaultKeyboard = showPicker,
                                onBack = { destination = AppDestination.DASHBOARD },
                                contentPadding = screenContentPadding
                            )
                        }
                    }
                }
            }
        }
        MathraSplashOverlay(visible = showSplash)
    }
}

@Composable
private fun MathraBottomBar(
    current: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onBackground
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = current == AppDestination.DASHBOARD,
            onClick = { onSelect(AppDestination.DASHBOARD) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.DASHBOARD) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_dashboard)
                )
            },
            label = { Text(stringResource(R.string.nav_dashboard)) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_dashboard")
        )
        NavigationBarItem(
            selected = current == AppDestination.THEME_STORE,
            onClick = { onSelect(AppDestination.THEME_STORE) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.THEME_STORE) Icons.Filled.Palette else Icons.Outlined.Palette,
                    contentDescription = "Themes"
                )
            },
            label = { Text("Themes") },
            colors = itemColors,
            modifier = Modifier.testTag("nav_themes")
        )
        NavigationBarItem(
            selected = current == AppDestination.STYLISH,
            onClick = { onSelect(AppDestination.STYLISH) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.STYLISH) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                    contentDescription = stringResource(R.string.nav_stylish)
                )
            },
            label = { Text(stringResource(R.string.nav_stylish)) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_stylish")
        )
        NavigationBarItem(
            selected = current == AppDestination.PREVIEW,
            onClick = { onSelect(AppDestination.PREVIEW) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.PREVIEW) Icons.Filled.Keyboard else Icons.Outlined.Keyboard,
                    contentDescription = stringResource(R.string.nav_preview)
                )
            },
            label = { Text(stringResource(R.string.nav_preview)) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_preview")
        )
        NavigationBarItem(
            selected = current == AppDestination.SETTINGS,
            onClick = { onSelect(AppDestination.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.nav_settings)
                )
            },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = itemColors,
            modifier = Modifier.testTag("nav_settings")
        )
    }
}

@Composable
private fun MathraNavRail(
    current: AppDestination,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        NavigationRailItem(
            selected = current == AppDestination.DASHBOARD,
            onClick = { onSelect(AppDestination.DASHBOARD) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.DASHBOARD) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_dashboard)
                )
            },
            label = { Text(stringResource(R.string.nav_dashboard)) },
            modifier = Modifier.testTag("rail_dashboard")
        )
        NavigationRailItem(
            selected = current == AppDestination.THEME_STORE,
            onClick = { onSelect(AppDestination.THEME_STORE) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.THEME_STORE) Icons.Filled.Palette else Icons.Outlined.Palette,
                    contentDescription = "Themes"
                )
            },
            label = { Text("Themes") },
            modifier = Modifier.testTag("rail_themes")
        )
        NavigationRailItem(
            selected = current == AppDestination.STYLISH,
            onClick = { onSelect(AppDestination.STYLISH) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.STYLISH) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                    contentDescription = stringResource(R.string.nav_stylish)
                )
            },
            label = { Text(stringResource(R.string.nav_stylish)) },
            modifier = Modifier.testTag("rail_stylish")
        )
        NavigationRailItem(
            selected = current == AppDestination.PREVIEW,
            onClick = { onSelect(AppDestination.PREVIEW) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.PREVIEW) Icons.Filled.Keyboard else Icons.Outlined.Keyboard,
                    contentDescription = stringResource(R.string.nav_preview)
                )
            },
            label = { Text(stringResource(R.string.nav_preview)) },
            modifier = Modifier.testTag("rail_preview")
        )
        NavigationRailItem(
            selected = current == AppDestination.SETTINGS,
            onClick = { onSelect(AppDestination.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (current == AppDestination.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.nav_settings)
                )
            },
            label = { Text(stringResource(R.string.nav_settings)) },
            modifier = Modifier.testTag("rail_settings")
        )
    }
}

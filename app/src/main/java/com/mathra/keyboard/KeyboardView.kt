package com.mathra.keyboard

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private data class ActiveKeyPreview(
    val label: String,
    val centerX: Float,
    val topY: Float,
    val isSinhala: Boolean
)

@Composable
fun KeyboardView(
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    theme: KeyboardThemePalette,
    actions: KeyboardActions,
    applyNavigationBarPadding: Boolean = true,
    showHideButton: Boolean = true,
    animationsEnabled: Boolean = true,
    batterySaverMode: Boolean = false,
    animationSpeed: Float = 1.0f,
    animationIntensity: Float = 0.7f,
    effectsSettings: EffectsSettings = EffectsSettings(
        animationsEnabled = animationsEnabled,
        batterySaverMode = batterySaverMode,
        animationSpeed = animationSpeed,
        animationIntensity = animationIntensity
    ),
    smartState: SmartFeaturesState = SmartFeaturesState(),
    voiceState: VoiceTypingState = VoiceTypingState(),
    isKeyboardVisible: Boolean = true,
    onKeySound: (() -> Unit)? = null,
    stylishFavoriteIds: Set<String> = emptySet(),
    onStylishStyleSelected: ((String) -> Unit)? = null,
    onCopyStylishText: ((String) -> Boolean)? = null,
    onEmojiUsed: ((String) -> Unit)? = null,
    onToggleFavoriteEmoji: ((String) -> Unit)? = null,
    onSelectSkinTone: ((EmojiSkinTone) -> Unit)? = null,
    onSelectSticker: ((StickerItem) -> Unit)? = null,
    onToggleFavoriteSticker: ((String) -> Unit)? = null,
    onToggleOnlineGif: ((Boolean) -> Unit)? = null,
    onShareGif: ((GifItem) -> Unit)? = null,
    onToggleFavoriteGif: ((GifItem) -> Unit)? = null,
    onSaveClipboardEntry: ((String) -> Unit)? = null,
    onTogglePinClipboard: ((String) -> Unit)? = null,
    onToggleFavoriteClipboard: ((String) -> Unit)? = null,
    onDeleteClipboardEntry: ((String) -> Unit)? = null,
    onClearClipboard: (() -> Unit)? = null,
    onSelectVoiceLanguage: ((VoiceLanguage) -> Unit)? = null,
    onStartVoice: (() -> Unit)? = null,
    onStopVoice: (() -> Unit)? = null,
    onRequestMicPermission: (() -> Unit)? = null,
    onClearVoicePreview: (() -> Unit)? = null,
    onOpenThemes: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val context = view.context
    val density = LocalDensity.current
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var activePreview by remember { mutableStateOf<ActiveKeyPreview?>(null) }
    var typingPulseCount by remember { mutableIntStateOf(0) }

    val customBgBitmap = remember(theme.backgroundImagePath) {
        KeyboardBitmapCache.loadBackground(theme.backgroundImagePath, maxWidthPx = 960, maxHeightPx = 540)
    }

    val effectiveAnimEnabled = effectsSettings.animationsEnabled && animationsEnabled
    val effectiveBatterySaver = effectsSettings.batterySaverMode || batterySaverMode

    val triggerHaptic: () -> Unit = {
        typingPulseCount += 1
        KeyboardHapticsEngine.performKeyHaptic(
            view = view,
            hapticsEnabled = settings.hapticFeedbackEnabled,
            mode = effectsSettings.vibrationMode,
            customIntensity = effectsSettings.vibrationIntensity
        )
        onKeySound?.invoke()
    }

    val allowPreviewPopup = settings.keyPreviewPopupEnabled && !uiState.editorContext.isPasswordField
    val rowHeight = settings.effectiveRowHeightDp.dp

    val rows = remember(
        uiState.mode,
        uiState.language,
        settings.showNumberRow,
        uiState.shiftState,
        uiState.editorContext
    ) {
        KeyboardLayout.rowsFor(
            mode = uiState.mode,
            language = uiState.language,
            showNumberRow = settings.showNumberRow,
            shiftState = uiState.shiftState,
            editorContext = uiState.editorContext
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
    ) {
        // Background layer: gradient + optional curated/user image + live animation Canvas
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(theme.backgroundTop, theme.backgroundBottom)
                    )
                )
        ) {
            if (customBgBitmap != null) {
                Image(
                    bitmap = customBgBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (theme.isDark) Color.Black.copy(alpha = 0.28f)
                            else Color.White.copy(alpha = 0.14f)
                        )
                )
            } else if (theme.backgroundImageRes != null) {
                Image(
                    painter = painterResource(id = theme.backgroundImageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (theme.isDark) Color.Black.copy(alpha = 0.22f)
                            else Color.White.copy(alpha = 0.12f)
                        )
                )
            }

            KeyboardAnimationLayer(
                theme = theme,
                animationsEnabled = effectiveAnimEnabled,
                batterySaverMode = effectiveBatterySaver,
                animationSpeed = effectsSettings.animationSpeed,
                animationIntensity = effectsSettings.animationIntensity,
                particleCount = effectsSettings.particleCount,
                backgroundOverride = effectsSettings.backgroundOverride,
                rgbPreset = effectsSettings.rgbPreset,
                rgbSpeed = effectsSettings.rgbSpeed,
                rgbBrightness = effectsSettings.rgbBrightness,
                isKeyboardVisible = isKeyboardVisible,
                teddyCharacter = effectsSettings.teddyCharacter,
                teddyShowBackground = effectsSettings.teddyShowBackground,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(bottom = 8.dp)
        ) {
            KeyboardTopBar(
                uiState = uiState,
                settings = settings,
                theme = theme,
                showHideButton = showHideButton,
                effectsSettings = effectsSettings.copy(
                    animationsEnabled = effectiveAnimEnabled,
                    batterySaverMode = effectiveBatterySaver
                ),
                smartState = smartState,
                typingPulseCount = typingPulseCount,
                isKeyboardVisible = isKeyboardVisible,
                onSuggestionClick = { word ->
                    triggerHaptic()
                    actions.onSuggestionSelected(word)
                },
                onEmojiSuggestionClick = { emoji ->
                    triggerHaptic()
                    actions.onEmojiSelected(emoji)
                    onEmojiUsed?.invoke(emoji)
                },
                onEmojiClick = {
                    triggerHaptic()
                    actions.onToggleEmoji()
                },
                onGifClick = {
                    triggerHaptic()
                    actions.onToggleGif()
                },
                onStickersClick = {
                    triggerHaptic()
                    actions.onToggleStickers()
                },
                onVoiceClick = {
                    triggerHaptic()
                    actions.onToggleVoice()
                },
                onClipboardClick = {
                    triggerHaptic()
                    actions.onToggleClipboard()
                },
                onStylishClick = {
                    triggerHaptic()
                    actions.onToggleStylish()
                },
                onThemesClick = {
                    triggerHaptic()
                    onOpenThemes?.invoke()
                },
                onSettingsClick = {
                    triggerHaptic()
                    onOpenSettings?.invoke()
                },
                onLanguageClick = {
                    triggerHaptic()
                    actions.onLanguageSwitch()
                },
                onHideClick = {
                    triggerHaptic()
                    actions.onHideRequested()
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            val bodyMode = when (uiState.mode) {
                KeyboardMode.EMOJI -> 1
                KeyboardMode.STYLISH -> 2
                KeyboardMode.STICKERS -> 3
                KeyboardMode.GIF -> 4
                KeyboardMode.CLIPBOARD -> 5
                KeyboardMode.VOICE -> 6
                else -> 0
            }

            AnimatedContent(
                targetState = bodyMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "keyboard_body_switch"
            ) { panel ->
                when (panel) {
                    1 -> AdvancedEmojiPanel(
                        uiState = uiState,
                        smartState = smartState,
                        rowHeight = rowHeight,
                        theme = theme,
                        onEmojiClick = { emoji ->
                            triggerHaptic()
                            actions.onEmojiSelected(emoji)
                            onEmojiUsed?.invoke(emoji)
                        },
                        onToggleFavoriteEmoji = { emoji ->
                            triggerHaptic()
                            onToggleFavoriteEmoji?.invoke(emoji)
                        },
                        onSelectSkinTone = { tone ->
                            triggerHaptic()
                            onSelectSkinTone?.invoke(tone)
                        },
                        onBackspace = {
                            triggerHaptic()
                            actions.onBackspace()
                        },
                        onReturnToLetters = {
                            triggerHaptic()
                            actions.onToggleEmoji()
                        }
                    )

                    2 -> KeyboardStylishPanel(
                        uiState = uiState,
                        rowHeight = rowHeight,
                        theme = theme,
                        favoriteStyleIds = stylishFavoriteIds,
                        onSelectLiveStyle = { styleId ->
                            triggerHaptic()
                            actions.onSelectStylishStyle(styleId)
                            onStylishStyleSelected?.invoke(styleId)
                        },
                        onInsertText = { text ->
                            triggerHaptic()
                            actions.onInsertStylishText(text)
                        },
                        onCopyText = { text ->
                            triggerHaptic()
                            onCopyStylishText?.invoke(text)
                                ?: StylishClipboardHelper.copyText(context, text)
                        },
                        onBackspace = {
                            triggerHaptic()
                            actions.onBackspace()
                        },
                        onReturnToLetters = {
                            triggerHaptic()
                            actions.onToggleStylish()
                        }
                    )

                    3 -> KeyboardStickerPanel(
                        uiState = uiState,
                        smartState = smartState,
                        rowHeight = rowHeight,
                        theme = theme,
                        onSelectSticker = { sticker ->
                            triggerHaptic()
                            onSelectSticker?.invoke(sticker)
                        },
                        onToggleFavoriteSticker = { stickerId ->
                            triggerHaptic()
                            onToggleFavoriteSticker?.invoke(stickerId)
                        },
                        onReturnToLetters = {
                            triggerHaptic()
                            actions.onToggleStickers()
                        }
                    )

                    4 -> KeyboardGifPanel(
                        uiState = uiState,
                        smartState = smartState,
                        rowHeight = rowHeight,
                        theme = theme,
                        onToggleOnlineGif = { enabled ->
                            triggerHaptic()
                            onToggleOnlineGif?.invoke(enabled)
                        },
                        onShareGif = { gif ->
                            triggerHaptic()
                            onShareGif?.invoke(gif)
                        },
                        onToggleFavoriteGif = { gif ->
                            triggerHaptic()
                            onToggleFavoriteGif?.invoke(gif)
                        },
                        onReturnToLetters = {
                            triggerHaptic()
                            actions.onToggleGif()
                        }
                    )

                    5 -> KeyboardClipboardPanel(
                        uiState = uiState,
                        smartState = smartState,
                        rowHeight = rowHeight,
                        theme = theme,
                        onInsertClip = { text ->
                            triggerHaptic()
                            actions.onInsertTextBlock(text)
                        },
                        onSaveFromSystemClipboard = { text ->
                            triggerHaptic()
                            onSaveClipboardEntry?.invoke(text)
                        },
                        onTogglePin = { id ->
                            triggerHaptic()
                            onTogglePinClipboard?.invoke(id)
                        },
                        onToggleFavorite = { id ->
                            triggerHaptic()
                            onToggleFavoriteClipboard?.invoke(id)
                        },
                        onDeleteClip = { id ->
                            triggerHaptic()
                            onDeleteClipboardEntry?.invoke(id)
                        },
                        onClearAll = {
                            triggerHaptic()
                            onClearClipboard?.invoke()
                        },
                        onReturnToLetters = {
                            triggerHaptic()
                            actions.onToggleClipboard()
                        }
                    )

                    6 -> KeyboardVoicePanel(
                        voiceState = voiceState,
                        selectedLanguage = smartState.voiceLanguage,
                        rowHeight = rowHeight,
                        theme = theme,
                        onSelectLanguage = { lang ->
                            triggerHaptic()
                            onSelectVoiceLanguage?.invoke(lang)
                        },
                        onStartListening = {
                            triggerHaptic()
                            onStartVoice?.invoke()
                        },
                        onStopListening = {
                            triggerHaptic()
                            onStopVoice?.invoke()
                        },
                        onRequestMicPermission = {
                            triggerHaptic()
                            onRequestMicPermission?.invoke()
                        },
                        onInsertRecognized = { text ->
                            triggerHaptic()
                            actions.onInsertTextBlock(text)
                        },
                        onClearPreview = { onClearVoicePreview?.invoke() },
                        onReturnToLetters = {
                            triggerHaptic()
                            onStopVoice?.invoke()
                            actions.onToggleVoice()
                        }
                    )

                    else -> Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        rows.forEachIndexed { rowIndex, rowKeys ->
                            val isHomeRowQwerty = (uiState.mode == KeyboardMode.ENGLISH ||
                                uiState.mode == KeyboardMode.SINHALA_PHONETIC) &&
                                ((settings.showNumberRow && rowIndex == 2) ||
                                    (!settings.showNumberRow && rowIndex == 1))
                            val isNumberRow = settings.showNumberRow && rowIndex == 0 &&
                                (uiState.mode == KeyboardMode.ENGLISH ||
                                    uiState.mode == KeyboardMode.SINHALA ||
                                    uiState.mode == KeyboardMode.SINHALA_SHIFT ||
                                    uiState.mode == KeyboardMode.SINHALA_PHONETIC)
                            val keyHeight = if (isNumberRow) (rowHeight * 0.78f) else rowHeight

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = if (isHomeRowQwerty) 14.dp else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowKeys.forEach { spec ->
                                    KeyboardKeyItem(
                                        spec = spec,
                                        uiState = uiState,
                                        settings = settings,
                                        theme = theme,
                                        keyHeight = keyHeight,
                                        isCompactRow = isNumberRow,
                                        keyEffectStyle = if (effectiveAnimEnabled && !effectiveBatterySaver) {
                                            effectsSettings.keyEffectStyle
                                        } else {
                                            KeyPressEffectStyle.NONE
                                        },
                                        rgbGlowAccent = if (effectsSettings.rgbPreset != RgbPreset.OFF && effectiveAnimEnabled && !effectiveBatterySaver) {
                                            rgbPaletteColors(effectsSettings.rgbPreset, 0.25f).firstOrNull()?.copy(alpha = 0.55f * effectsSettings.rgbBrightness)
                                        } else {
                                            null
                                        },
                                        onPressStart = { label, centerX, topY, isSinhala ->
                                            if (allowPreviewPopup) {
                                                activePreview = ActiveKeyPreview(
                                                    label = label,
                                                    centerX = centerX - rootOrigin.x,
                                                    topY = topY - rootOrigin.y,
                                                    isSinhala = isSinhala
                                                )
                                            }
                                        },
                                        onPressEnd = { activePreview = null },
                                        onHaptic = triggerHaptic,
                                        actions = actions,
                                        modifier = Modifier.weight(spec.weight)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LanguagePickerOverlay(
            visible = uiState.isLanguageMenuVisible,
            selectedLanguage = uiState.language,
            theme = theme,
            onSelectLanguage = { lang ->
                triggerHaptic()
                actions.onSetLanguage(lang)
            },
            onDismiss = { actions.onDismissLanguageMenu() },
            modifier = Modifier
                .matchParentSize()
                .zIndex(10f)
        )

        val preview = activePreview
        if (preview != null && allowPreviewPopup && !uiState.isLanguageMenuVisible) {
            val bubbleWidthPx = with(density) { 52.dp.toPx() }
            val bubbleHeightPx = with(density) { 56.dp.toPx() }
            val offsetX = (preview.centerX - bubbleWidthPx / 2f).roundToInt()
            val offsetY = (preview.topY - bubbleHeightPx - with(density) { 6.dp.toPx() }).roundToInt()

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .zIndex(12f)
                    .offset { IntOffset(offsetX, offsetY) }
                    .size(width = 52.dp, height = 56.dp)
                    .shadow(8.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black.copy(alpha = 0.2f))
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.popupBackground)
            ) {
                Text(
                    text = preview.label,
                    color = theme.popupText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (preview.isSinhala) NotoSansSinhalaFontFamily else theme.fontId.toFontFamily()
                )
            }
        }
    }
}

@Composable
private fun KeyboardKeyItem(
    spec: KeySpec,
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    theme: KeyboardThemePalette,
    keyHeight: Dp,
    isCompactRow: Boolean,
    keyEffectStyle: KeyPressEffectStyle,
    rgbGlowAccent: Color?,
    onPressStart: (label: String, centerX: Float, topY: Float, isSinhala: Boolean) -> Unit,
    onPressEnd: () -> Unit,
    onHaptic: () -> Unit,
    actions: KeyboardActions,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 28.dp.toPx() }

    var isPressed by remember { mutableStateOf(false) }
    var keyTopLeft by remember { mutableStateOf(Offset.Zero) }
    var keyWidthPx by remember { mutableStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = when {
            !isPressed -> 1f
            keyEffectStyle == KeyPressEffectStyle.SOFT_BOUNCE -> 0.88f
            keyEffectStyle == KeyPressEffectStyle.PRESS_3D -> 0.96f
            keyEffectStyle == KeyPressEffectStyle.NONE -> 1f
            else -> 0.93f
        },
        animationSpec = if (keyEffectStyle == KeyPressEffectStyle.SOFT_BOUNCE) {
            spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioMediumBouncy)
        } else {
            spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.72f)
        },
        label = "key_scale"
    )
    val pressOffsetY by animateDpAsState(
        targetValue = when {
            !isPressed -> 0.dp
            keyEffectStyle == KeyPressEffectStyle.PRESS_3D -> 3.5.dp
            keyEffectStyle == KeyPressEffectStyle.NONE -> 0.dp
            else -> 1.5.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "key_offset"
    )
    val effectProgress by animateFloatAsState(
        targetValue = if (isPressed && keyEffectStyle != KeyPressEffectStyle.NONE) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "key_effect_progress"
    )

    val isShiftActive = spec is KeySpec.ShiftKey && (
        (spec.isSinhalaPageToggle && uiState.mode == KeyboardMode.SINHALA_SHIFT) ||
            (!spec.isSinhalaPageToggle && uiState.shiftState != ShiftState.OFF)
        )

    val keyAlpha = theme.keyAlpha.coerceIn(0.35f, 1f)
    val bgColor by animateColorAsState(
        targetValue = when {
            isPressed && keyEffectStyle == KeyPressEffectStyle.COLOR_TRANSITION ->
                theme.toolbarAccent.copy(alpha = (0.36f * keyAlpha).coerceIn(0.25f, 0.95f))
            spec is KeySpec.ShiftKey && isShiftActive -> theme.shiftActiveBackground
            spec is KeySpec.EnterKey -> theme.enterBackgroundTop
            spec is KeySpec.SpaceKey -> (if (isPressed) theme.keyPressedBackground else theme.spaceBackground).copy(alpha = keyAlpha)
            spec is KeySpec.CharacterKey -> (if (isPressed) theme.keyPressedBackground else theme.keyBackground).copy(alpha = keyAlpha)
            else -> (if (isPressed) theme.specialKeyPressedBackground else theme.specialKeyBackground).copy(alpha = keyAlpha)
        },
        label = "key_bg"
    )

    val shadowColor = when {
        spec is KeySpec.EnterKey -> theme.enterBackgroundBottom
        spec is KeySpec.ShiftKey && isShiftActive -> theme.enterBackgroundBottom.copy(alpha = 0.45f)
        spec is KeySpec.CharacterKey || spec is KeySpec.SpaceKey -> theme.keyShadow.copy(alpha = keyAlpha)
        else -> theme.specialKeyShadow.copy(alpha = keyAlpha)
    }

    val contentColor = when {
        spec is KeySpec.ShiftKey && isShiftActive -> theme.shiftActiveContent
        spec is KeySpec.EnterKey -> theme.enterContent
        spec is KeySpec.CharacterKey || spec is KeySpec.SpaceKey -> theme.keyText
        else -> theme.specialKeyText
    }

    val contentDesc = when (spec) {
        is KeySpec.CharacterKey -> spec.displayLabel
        is KeySpec.ShiftKey -> if (uiState.shiftState == ShiftState.CAPS_LOCK) {
            stringResource(R.string.cd_key_caps)
        } else {
            stringResource(R.string.cd_key_shift)
        }
        is KeySpec.BackspaceKey -> stringResource(R.string.cd_key_backspace)
        is KeySpec.ModeKey -> if (spec.targetMode == KeyboardMode.SYMBOLS_1 || spec.targetMode == KeyboardMode.SYMBOLS_2) {
            stringResource(R.string.cd_key_symbols)
        } else {
            stringResource(R.string.cd_key_letters)
        }
        is KeySpec.LanguageKey -> stringResource(R.string.cd_key_language)
        is KeySpec.EmojiKey -> stringResource(R.string.cd_key_emoji)
        is KeySpec.SpaceKey -> stringResource(R.string.cd_key_space)
        is KeySpec.EnterKey -> stringResource(R.string.cd_key_enter)
    }

    val currentActions by rememberUpdatedState(actions)
    val currentSpec by rememberUpdatedState(spec)
    val currentSettings by rememberUpdatedState(settings)
    val currentOnHaptic by rememberUpdatedState(onHaptic)
    val currentOnPressStart by rememberUpdatedState(onPressStart)
    val currentOnPressEnd by rememberUpdatedState(onPressEnd)

    val performAction: () -> Unit = {
        when (val s = currentSpec) {
            is KeySpec.CharacterKey -> currentActions.onCharacterKey(s)
            is KeySpec.ShiftKey -> currentActions.onShiftTap()
            is KeySpec.BackspaceKey -> currentActions.onBackspace()
            is KeySpec.ModeKey -> currentActions.onModeSwitch(s.targetMode)
            is KeySpec.LanguageKey -> currentActions.onLanguageSwitch()
            is KeySpec.EmojiKey -> currentActions.onToggleEmoji()
            is KeySpec.SpaceKey -> currentActions.onSpace()
            is KeySpec.EnterKey -> currentActions.onEnter()
        }
    }

    val cornerDp = if (isCompactRow) (theme.keyCornerRadiusDp - 2f).coerceAtLeast(4f).dp else theme.keyCornerRadiusDp.dp
    val cornerShape = RoundedCornerShape(cornerDp)
    val shadowThickness = theme.keyShadowElevationDp.coerceIn(0f, 5f).dp
    val latinFont = theme.fontId.toFontFamily()

    Box(
        modifier = modifier
            .height(keyHeight)
            .testTag(spec.testTag)
            .onGloballyPositioned { coords ->
                keyTopLeft = coords.positionInRoot()
                keyWidthPx = coords.size.width.toFloat()
            }
            .semantics {
                role = Role.Button
                contentDescription = contentDesc
                onClick {
                    currentOnHaptic()
                    performAction()
                    true
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(spec.testTag) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    currentOnHaptic()

                    val s = currentSpec
                    if (s is KeySpec.CharacterKey) {
                        currentOnPressStart(
                            s.displayLabel,
                            keyTopLeft.x + keyWidthPx / 2f,
                            keyTopLeft.y,
                            s.isSinhala
                        )
                    }

                    var repeatJob: Job? = null
                    var longPressJob: Job? = null
                    var handledSpecialGesture = false

                    if (s is KeySpec.BackspaceKey) {
                        currentActions.onBackspace()
                        repeatJob = coroutineScope.launch {
                            delay(420L)
                            while (true) {
                                currentActions.onBackspace()
                                currentOnHaptic()
                                delay(55L)
                            }
                        }
                    } else if (s is KeySpec.SpaceKey || s is KeySpec.LanguageKey) {
                        longPressJob = coroutineScope.launch {
                            delay(460L)
                            handledSpecialGesture = true
                            currentOnHaptic()
                            currentActions.onShowLanguageMenu()
                        }
                    }

                    val startX = down.position.x
                    var releasedNormally = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            releasedNormally = true
                            break
                        }
                        if (s is KeySpec.SpaceKey && !handledSpecialGesture &&
                            currentSettings.spacebarSwipeLanguageEnabled
                        ) {
                            val dx = change.position.x - startX
                            if (abs(dx) >= swipeThresholdPx) {
                                handledSpecialGesture = true
                                longPressJob?.cancel()
                                currentOnHaptic()
                                currentActions.onSpacebarLanguageSwipe(swipeRight = dx > 0f)
                                change.consume()
                            }
                        }
                    }

                    repeatJob?.cancel()
                    longPressJob?.cancel()
                    isPressed = false
                    currentOnPressEnd()

                    if (releasedNormally && !handledSpecialGesture && s !is KeySpec.BackspaceKey) {
                        performAction()
                    }
                }
            }
    ) {
        if (shadowThickness > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = shadowThickness.coerceAtMost(2.5.dp))
                    .clip(cornerShape)
                    .background(shadowColor)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isPressed) (shadowThickness * 0.25f) else shadowThickness)
                .offset(y = pressOffsetY)
                .clip(cornerShape)
                .background(
                    if (spec is KeySpec.EnterKey) {
                        Brush.verticalGradient(
                            colors = listOf(theme.enterBackgroundTop, theme.enterBackgroundBottom)
                        )
                    } else {
                        Brush.verticalGradient(colors = listOf(bgColor, bgColor))
                    }
                )
                .then(
                    if (rgbGlowAccent != null && spec !is KeySpec.EnterKey) {
                        Modifier.border(1.dp, rgbGlowAccent, cornerShape)
                    } else if (theme.keyBorderWidthDp > 0f && spec !is KeySpec.EnterKey) {
                        Modifier.border(theme.keyBorderWidthDp.dp, theme.keyBorderColor, cornerShape)
                    } else {
                        Modifier
                    }
                )
        ) {
            // Selected Phase 05 keypress visual effect
            if (effectProgress > 0.02f) {
                val fxAccent = rgbGlowAccent ?: theme.toolbarAccent
                when (keyEffectStyle) {
                    KeyPressEffectStyle.RIPPLE -> {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .graphicsLayer {
                                    val s = 0.5f + effectProgress * 1.45f
                                    scaleX = s
                                    scaleY = s
                                    alpha = (0.36f * (1f - effectProgress * 0.65f)).coerceAtLeast(0f)
                                }
                                .clip(CircleShape)
                                .background(fxAccent)
                        )
                    }
                    KeyPressEffectStyle.GLOW -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            fxAccent.copy(alpha = 0.48f * effectProgress),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                    KeyPressEffectStyle.BUBBLE_POP -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = minOf(size.width, size.height) * (0.28f + 0.25f * effectProgress)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.55f * (1f - effectProgress * 0.5f)),
                                radius = r,
                                center = Offset(size.width * 0.5f, size.height * (0.65f - 0.3f * effectProgress))
                            )
                            drawCircle(
                                color = fxAccent.copy(alpha = 0.45f * effectProgress),
                                radius = r * 0.4f,
                                center = Offset(size.width * 0.3f, size.height * (0.4f - 0.2f * effectProgress))
                            )
                        }
                    }
                    KeyPressEffectStyle.HEART_POP -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawHeart(
                                center = Offset(size.width * 0.5f, size.height * (0.55f - 0.28f * effectProgress)),
                                size = minOf(size.width, size.height) * (0.20f + 0.16f * effectProgress),
                                color = fxAccent.copy(alpha = 0.65f * effectProgress)
                            )
                        }
                    }
                    KeyPressEffectStyle.SPARKLE_BURST -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            val d = minOf(size.width, size.height) * (0.2f + 0.32f * effectProgress)
                            val c = fxAccent.copy(alpha = 0.72f * effectProgress)
                            drawCircle(c, radius = 3.2f, center = Offset(cx - d, cy - d * 0.55f))
                            drawCircle(c, radius = 2.8f, center = Offset(cx + d, cy - d * 0.45f))
                            drawCircle(Color.White.copy(alpha = 0.7f * effectProgress), radius = 2.6f, center = Offset(cx + d * 0.45f, cy + d * 0.55f))
                            drawCircle(c, radius = 2.4f, center = Offset(cx - d * 0.55f, cy + d * 0.45f))
                        }
                    }
                    else -> Unit
                }
            }

            when (spec) {
                is KeySpec.CharacterKey -> {
                    if (!spec.hint.isNullOrEmpty() && !isCompactRow) {
                        Text(
                            text = spec.hint,
                            color = if (uiState.mode == KeyboardMode.SINHALA_PHONETIC) {
                                theme.toolbarAccent.copy(alpha = 0.85f)
                            } else {
                                theme.keySubText
                            },
                            fontSize = if (uiState.mode == KeyboardMode.SINHALA_PHONETIC) 10.sp else 9.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = if (uiState.mode == KeyboardMode.SINHALA_PHONETIC) {
                                NotoSansSinhalaFontFamily
                            } else {
                                PlusJakartaSansFontFamily
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 3.dp, top = 1.dp)
                        )
                    }
                    Text(
                        text = spec.displayLabel,
                        color = contentColor,
                        fontSize = when {
                            spec.isSinhala && spec.displayLabel.length > 2 -> 12.sp
                            spec.isSinhala -> 17.sp
                            isCompactRow -> 16.sp
                            else -> 20.sp
                        },
                        fontWeight = FontWeight.Medium,
                        fontFamily = if (spec.isSinhala) NotoSansSinhalaFontFamily else latinFont,
                        maxLines = 1
                    )
                }

                is KeySpec.ShiftKey -> {
                    if (spec.isSinhalaPageToggle) {
                        Text(
                            text = if (uiState.mode == KeyboardMode.SINHALA_SHIFT) "ක" else "අආ",
                            color = contentColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = NotoSansSinhalaFontFamily
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (uiState.shiftState == ShiftState.OFF) {
                                    Icons.Rounded.KeyboardArrowUp
                                } else {
                                    Icons.Filled.ArrowUpward
                                },
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(if (uiState.shiftState == ShiftState.OFF) 24.dp else 20.dp)
                            )
                            if (uiState.shiftState == ShiftState.CAPS_LOCK) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(width = 14.dp, height = 2.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(contentColor)
                                )
                            }
                        }
                    }
                }

                is KeySpec.BackspaceKey -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                is KeySpec.ModeKey -> {
                    Text(
                        text = spec.label,
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (spec.label == "සිං") NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily,
                        maxLines = 1
                    )
                }

                is KeySpec.LanguageKey -> {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                is KeySpec.EmojiKey -> {
                    Icon(
                        imageVector = Icons.Outlined.SentimentSatisfiedAlt,
                        contentDescription = null,
                        tint = theme.emojiButtonColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                is KeySpec.SpaceKey -> {
                    Text(
                        text = spec.label,
                        color = theme.keySubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = if (uiState.language != KeyboardLanguage.ENGLISH) {
                            NotoSansSinhalaFontFamily
                        } else {
                            latinFont
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                is KeySpec.EnterKey -> {
                    val icon = when (uiState.editorContext.enterAction) {
                        EnterAction.DONE -> Icons.Filled.Check
                        EnterAction.SEARCH -> Icons.Filled.Search
                        EnterAction.SEND -> Icons.AutoMirrored.Filled.Send
                        EnterAction.GO, EnterAction.NEXT -> Icons.AutoMirrored.Filled.ArrowForward
                        EnterAction.NEWLINE -> Icons.AutoMirrored.Filled.KeyboardReturn
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmojiPanel(
    uiState: KeyboardUiState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onCategorySelected: (Int) -> Unit,
    onEmojiClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    val categories = KeyboardLayout.emojiCategories
    val selectedCategory = categories.getOrElse(uiState.selectedEmojiCategoryIndex) { categories.first() }
    val gridHeight = (rowHeight * 3.4f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEachIndexed { index, category ->
                val isSelected = index == uiState.selectedEmojiCategoryIndex
                Surface(
                    onClick = { onCategorySelected(index) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.7f),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .testTag("emoji_cat_${category.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(text = category.icon, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = category.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = if (isSelected) theme.shiftActiveContent else theme.keyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(8),
            contentPadding = PaddingValues(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.keyBackground.copy(alpha = 0.55f))
                .padding(6.dp)
        ) {
            items(selectedCategory.emojis) { emoji ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEmojiClick(emoji) }
                        .semantics { contentDescription = "Insert emoji $emoji" }
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onReturnToLetters,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier
                    .height(42.dp)
                    .weight(1.6f)
                    .testTag("emoji_back_to_abc")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = when (uiState.language) {
                            KeyboardLanguage.SINHALA -> "සිං"
                            KeyboardLanguage.SINHALA_PHONETIC -> "SI·P"
                            KeyboardLanguage.ENGLISH -> "ABC"
                        },
                        color = theme.specialKeyText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        fontFamily = PlusJakartaSansFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.weight(2.8f))

            Surface(
                onClick = onBackspace,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier
                    .height(42.dp)
                    .weight(1.4f)
                    .testTag("emoji_backspace")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.cd_key_backspace),
                        tint = theme.specialKeyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

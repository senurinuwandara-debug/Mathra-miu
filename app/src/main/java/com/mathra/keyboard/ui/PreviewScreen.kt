package com.mathra.keyboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.mathra.keyboard.EffectsSettings
import com.mathra.keyboard.KeyboardActions
import com.mathra.keyboard.KeyboardMode
import com.mathra.keyboard.KeyboardSettings
import com.mathra.keyboard.KeyboardView
import com.mathra.keyboard.StylishStoreState
import com.mathra.keyboard.ThemeStoreState

import com.mathra.keyboard.EmojiSkinTone
import com.mathra.keyboard.GifItem
import com.mathra.keyboard.SmartFeaturesState
import com.mathra.keyboard.StickerItem
import com.mathra.keyboard.VoiceLanguage
import com.mathra.keyboard.VoiceTypingState

@Composable
fun PreviewScreen(
    previewText: String,
    settings: KeyboardSettings,
    themeStoreState: ThemeStoreState,
    stylishState: StylishStoreState,
    effectsState: EffectsSettings,
    smartState: SmartFeaturesState,
    voiceState: VoiceTypingState,
    actions: KeyboardActions,
    onClearText: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onSwitchMode: (KeyboardMode) -> Unit,
    onSelectStylishStyle: (String) -> Unit,
    onCopyStylishText: (String) -> Boolean,
    onKeySound: () -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenSettings: () -> Unit,
    onEmojiUsed: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit,
    onSelectSkinTone: (EmojiSkinTone) -> Unit,
    onSelectSticker: (StickerItem) -> Unit,
    onToggleFavoriteSticker: (String) -> Unit,
    onToggleOnlineGif: (Boolean) -> Unit,
    onShareGif: (GifItem) -> Unit,
    onToggleFavoriteGif: (GifItem) -> Unit,
    onSaveClipboardEntry: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onToggleFavoriteClipboard: (String) -> Unit,
    onDeleteClipboardEntry: (String) -> Unit,
    onClearClipboard: () -> Unit,
    onSelectVoiceLanguage: (VoiceLanguage) -> Unit,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onClearVoicePreview: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val uiState by actions.state.collectAsState()
    val theme = themeStoreState.activeTheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.preview_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.preview_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeChip(
                    label = stringResource(R.string.preview_mode_english),
                    selected = uiState.mode == KeyboardMode.ENGLISH,
                    onClick = { onSwitchMode(KeyboardMode.ENGLISH) },
                    testTag = "preview_mode_en"
                )
                ModeChip(
                    label = stringResource(R.string.preview_mode_sinhala),
                    selected = uiState.mode == KeyboardMode.SINHALA || uiState.mode == KeyboardMode.SINHALA_SHIFT,
                    onClick = { onSwitchMode(KeyboardMode.SINHALA) },
                    useSinhalaFont = true,
                    testTag = "preview_mode_si"
                )
                ModeChip(
                    label = stringResource(R.string.preview_mode_phonetic),
                    selected = uiState.mode == KeyboardMode.SINHALA_PHONETIC,
                    onClick = { onSwitchMode(KeyboardMode.SINHALA_PHONETIC) },
                    testTag = "preview_mode_phonetic"
                )
                ModeChip(
                    label = stringResource(R.string.preview_mode_symbols),
                    selected = uiState.mode == KeyboardMode.SYMBOLS_1 || uiState.mode == KeyboardMode.SYMBOLS_2,
                    onClick = { onSwitchMode(KeyboardMode.SYMBOLS_1) },
                    testTag = "preview_mode_sym"
                )
                ModeChip(
                    label = stringResource(R.string.preview_mode_emoji),
                    selected = uiState.mode == KeyboardMode.EMOJI,
                    onClick = { onSwitchMode(KeyboardMode.EMOJI) },
                    testTag = "preview_mode_emoji"
                )
                ModeChip(
                    label = stringResource(R.string.preview_mode_stylish),
                    selected = uiState.mode == KeyboardMode.STYLISH,
                    onClick = { onSwitchMode(KeyboardMode.STYLISH) },
                    testTag = "preview_mode_stylish"
                )
                ModeChip(
                    label = "Stickers",
                    selected = uiState.mode == KeyboardMode.STICKERS,
                    onClick = { onSwitchMode(KeyboardMode.STICKERS) },
                    testTag = "preview_mode_stickers"
                )
                ModeChip(
                    label = "GIF",
                    selected = uiState.mode == KeyboardMode.GIF,
                    onClick = { onSwitchMode(KeyboardMode.GIF) },
                    testTag = "preview_mode_gif"
                )
                ModeChip(
                    label = "Clipboard",
                    selected = uiState.mode == KeyboardMode.CLIPBOARD,
                    onClick = { onSwitchMode(KeyboardMode.CLIPBOARD) },
                    testTag = "preview_mode_clipboard"
                )
                ModeChip(
                    label = "Voice",
                    selected = uiState.mode == KeyboardMode.VOICE,
                    onClick = { onSwitchMode(KeyboardMode.VOICE) },
                    testTag = "preview_mode_voice"
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${theme.name} · ${stringResource(R.string.preview_buffer_label)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = onClearText,
                            modifier = Modifier.testTag("preview_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear preview text",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = if (previewText.isEmpty()) stringResource(R.string.preview_hint) else previewText,
                        color = if (previewText.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontSize = if (previewText.isEmpty()) 13.sp else 18.sp,
                        lineHeight = if (previewText.isEmpty()) 19.sp else 26.sp,
                        fontFamily = NotoSansSinhalaFontFamily,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("preview_buffer_text")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickThemes = themeStoreState.recentThemeIds
                    .mapNotNull { id -> themeStoreState.allAvailableThemes.firstOrNull { it.id == id } }
                    .ifEmpty { themeStoreState.allAvailableThemes.take(6) }
                    .take(6)

                quickThemes.forEach { palette ->
                    val isSelected = palette.id == themeStoreState.selectedThemeId
                    Surface(
                        onClick = { onSelectTheme(palette.id) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("preview_theme_${palette.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(palette.enterBackgroundTop)
                            )
                            Text(
                                text = palette.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = PlusJakartaSansFontFamily,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenThemeStore,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("preview_open_store_chip")
                ) {
                    Text(
                        text = "More themes →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.preview_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        KeyboardView(
            uiState = uiState,
            settings = settings,
            theme = theme,
            actions = actions,
            applyNavigationBarPadding = false,
            showHideButton = false,
            animationsEnabled = effectsState.animationsEnabled && themeStoreState.animationsEnabled,
            batterySaverMode = effectsState.batterySaverMode || themeStoreState.batterySaverMode,
            animationSpeed = effectsState.animationSpeed,
            animationIntensity = effectsState.animationIntensity,
            effectsSettings = effectsState,
            smartState = smartState,
            voiceState = voiceState,
            isKeyboardVisible = true,
            onKeySound = onKeySound,
            stylishFavoriteIds = stylishState.favoriteStyleIds,
            onStylishStyleSelected = onSelectStylishStyle,
            onCopyStylishText = onCopyStylishText,
            onEmojiUsed = onEmojiUsed,
            onToggleFavoriteEmoji = onToggleFavoriteEmoji,
            onSelectSkinTone = onSelectSkinTone,
            onSelectSticker = onSelectSticker,
            onToggleFavoriteSticker = onToggleFavoriteSticker,
            onToggleOnlineGif = onToggleOnlineGif,
            onShareGif = onShareGif,
            onToggleFavoriteGif = onToggleFavoriteGif,
            onSaveClipboardEntry = onSaveClipboardEntry,
            onTogglePinClipboard = onTogglePinClipboard,
            onToggleFavoriteClipboard = onToggleFavoriteClipboard,
            onDeleteClipboardEntry = onDeleteClipboardEntry,
            onClearClipboard = onClearClipboard,
            onSelectVoiceLanguage = onSelectVoiceLanguage,
            onStartVoice = onStartVoice,
            onStopVoice = onStopVoice,
            onRequestMicPermission = onRequestMicPermission,
            onClearVoicePreview = onClearVoicePreview,
            onOpenThemes = onOpenThemeStore,
            onOpenSettings = onOpenSettings,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
        )
        Spacer(modifier = Modifier.height(contentPadding.calculateBottomPadding()))
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    useSinhalaFont: Boolean = false,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (useSinhalaFont) NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

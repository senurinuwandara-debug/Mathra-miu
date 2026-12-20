package com.mathra.keyboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun KeyboardTopBar(
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    theme: KeyboardThemePalette,
    showHideButton: Boolean,
    effectsSettings: EffectsSettings = EffectsSettings(),
    smartState: SmartFeaturesState = SmartFeaturesState(),
    typingPulseCount: Int = 0,
    isKeyboardVisible: Boolean = true,
    onSuggestionClick: (String) -> Unit,
    onEmojiSuggestionClick: (String) -> Unit = {},
    onEmojiClick: () -> Unit,
    onGifClick: () -> Unit = {},
    onStickersClick: () -> Unit = {},
    onVoiceClick: () -> Unit = {},
    onClipboardClick: () -> Unit = {},
    onStylishClick: () -> Unit,
    onThemesClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onLanguageClick: () -> Unit,
    onHideClick: () -> Unit
) {
    val isPrivate = uiState.editorContext.shouldDisableLearning
    val isOverlayPanel = uiState.mode == KeyboardMode.EMOJI ||
        uiState.mode == KeyboardMode.STYLISH ||
        uiState.mode == KeyboardMode.GIF ||
        uiState.mode == KeyboardMode.STICKERS ||
        uiState.mode == KeyboardMode.VOICE ||
        uiState.mode == KeyboardMode.CLIPBOARD

    val showSuggestionStrip = !isPrivate &&
        settings.suggestionsEnabled &&
        uiState.suggestions.isNotEmpty() &&
        !isOverlayPanel &&
        uiState.mode != KeyboardMode.SYMBOLS_1 &&
        uiState.mode != KeyboardMode.SYMBOLS_2 &&
        uiState.mode != KeyboardMode.NUMBER_PAD &&
        (uiState.composingWord.isNotEmpty() || uiState.mode == KeyboardMode.SINHALA_PHONETIC)

    val visibleActions = smartState.visibleToolbarActions(isPrivateField = isPrivate)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(theme.toolbarBackground)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showSuggestionStrip) {
            IconButton(
                onClick = onEmojiClick,
                modifier = Modifier.testTag("toolbar_emoji_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.SentimentSatisfiedAlt,
                    contentDescription = stringResource(R.string.cd_key_emoji),
                    tint = theme.emojiButtonColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            SuggestionStrip(
                uiState = uiState,
                theme = theme,
                onSuggestionClick = onSuggestionClick,
                onEmojiSuggestionClick = onEmojiSuggestionClick,
                modifier = Modifier.weight(1f)
            )
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                visibleActions.forEach { action ->
                    val highlighted = when (action) {
                        ToolbarAction.EMOJI -> uiState.mode == KeyboardMode.EMOJI
                        ToolbarAction.GIF -> uiState.mode == KeyboardMode.GIF
                        ToolbarAction.STICKERS -> uiState.mode == KeyboardMode.STICKERS
                        ToolbarAction.VOICE -> uiState.mode == KeyboardMode.VOICE
                        ToolbarAction.CLIPBOARD -> uiState.mode == KeyboardMode.CLIPBOARD
                        ToolbarAction.STYLISH -> uiState.mode == KeyboardMode.STYLISH ||
                            uiState.activeStylishStyleId != StylishTextEngine.STYLE_PLAIN_ID
                        ToolbarAction.THEMES, ToolbarAction.SETTINGS -> false
                    }
                    val icon = when (action) {
                        ToolbarAction.EMOJI -> Icons.Outlined.SentimentSatisfiedAlt
                        ToolbarAction.GIF -> Icons.Filled.Gif
                        ToolbarAction.STICKERS -> Icons.Outlined.StickyNote2
                        ToolbarAction.VOICE -> Icons.Filled.Mic
                        ToolbarAction.CLIPBOARD -> Icons.Filled.ContentPaste
                        ToolbarAction.STYLISH -> Icons.Filled.AutoAwesome
                        ToolbarAction.THEMES -> Icons.Filled.Palette
                        ToolbarAction.SETTINGS -> Icons.Filled.Settings
                    }
                    val onClick = when (action) {
                        ToolbarAction.EMOJI -> onEmojiClick
                        ToolbarAction.GIF -> onGifClick
                        ToolbarAction.STICKERS -> onStickersClick
                        ToolbarAction.VOICE -> onVoiceClick
                        ToolbarAction.CLIPBOARD -> onClipboardClick
                        ToolbarAction.STYLISH -> onStylishClick
                        ToolbarAction.THEMES -> onThemesClick
                        ToolbarAction.SETTINGS -> onSettingsClick
                    }
                    IconButton(
                        onClick = onClick,
                        modifier = Modifier.testTag("toolbar_${action.id}_button")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = action.label,
                            tint = when {
                                highlighted -> theme.toolbarAccent
                                action == ToolbarAction.EMOJI -> theme.emojiButtonColor
                                else -> theme.toolbarContent.copy(alpha = 0.82f)
                            },
                            modifier = Modifier.size(if (action == ToolbarAction.GIF) 24.dp else 19.dp)
                        )
                    }
                }

                if (isPrivate) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.privateBadgeBackground)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = theme.privateBadgeContent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Private",
                            color = theme.privateBadgeContent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = PlusJakartaSansFontFamily
                        )
                    }
                } else if (effectsSettings.teddyCharacter != TeddyCharacter.NONE) {
                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                        AnimatedTeddyMascot(
                            character = effectsSettings.teddyCharacter,
                            typingPulseCount = typingPulseCount,
                            animationsEnabled = effectsSettings.animationsEnabled && isKeyboardVisible,
                            batterySaverMode = effectsSettings.batterySaverMode,
                            size = 28.dp
                        )
                    }
                }
            }

            Surface(
                onClick = onLanguageClick,
                shape = RoundedCornerShape(50),
                color = if (uiState.language != KeyboardLanguage.ENGLISH) {
                    theme.shiftActiveBackground.copy(alpha = 0.85f)
                } else {
                    theme.specialKeyBackground.copy(alpha = 0.6f)
                },
                modifier = Modifier
                    .padding(start = 2.dp)
                    .testTag("toolbar_language_switch")
                    .semantics { contentDescription = "Switch keyboard language" }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = when (uiState.language) {
                            KeyboardLanguage.ENGLISH -> "EN"
                            KeyboardLanguage.SINHALA -> "සිං"
                            KeyboardLanguage.SINHALA_PHONETIC -> "SI·P"
                        },
                        color = if (uiState.language != KeyboardLanguage.ENGLISH) {
                            theme.shiftActiveContent
                        } else {
                            theme.toolbarContent
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (uiState.language == KeyboardLanguage.SINHALA) {
                            NotoSansSinhalaFontFamily
                        } else {
                            PlusJakartaSansFontFamily
                        }
                    )
                }
            }
        }

        if (showHideButton) {
            IconButton(
                onClick = onHideClick,
                modifier = Modifier.testTag("toolbar_hide_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardHide,
                    contentDescription = stringResource(R.string.cd_key_hide),
                    tint = theme.toolbarContent,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun BrandAndLanguageToolbar(
    uiState: KeyboardUiState,
    theme: KeyboardThemePalette,
    isPrivate: Boolean,
    effectsSettings: EffectsSettings,
    typingPulseCount: Int,
    isKeyboardVisible: Boolean,
    onLanguageClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (effectsSettings.teddyCharacter != TeddyCharacter.NONE) {
                AnimatedTeddyMascot(
                    character = effectsSettings.teddyCharacter,
                    typingPulseCount = typingPulseCount,
                    animationsEnabled = effectsSettings.animationsEnabled && isKeyboardVisible,
                    batterySaverMode = effectsSettings.batterySaverMode,
                    size = 30.dp
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_mathra_teddy_icon_1797763182405),
                    contentDescription = stringResource(R.string.brand_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                )
            }
            if (isPrivate) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.privateBadgeBackground)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = theme.privateBadgeContent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Private",
                        color = theme.privateBadgeContent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = PlusJakartaSansFontFamily
                    )
                }
            } else {
                val activeStyleName = if (uiState.activeStylishStyleId != StylishTextEngine.STYLE_PLAIN_ID) {
                    StylishTextEngine.presetById(uiState.activeStylishStyleId)?.name
                } else {
                    null
                }
                Text(
                    text = activeStyleName ?: "Mathra",
                    color = if (activeStyleName != null) theme.toolbarAccent else theme.toolbarContent,
                    fontSize = if (activeStyleName != null) 12.sp else 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FredokaFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            onClick = onLanguageClick,
            shape = RoundedCornerShape(50),
            color = if (uiState.language != KeyboardLanguage.ENGLISH) {
                theme.shiftActiveBackground.copy(alpha = 0.85f)
            } else {
                theme.specialKeyBackground.copy(alpha = 0.6f)
            },
            modifier = Modifier
                .testTag("toolbar_language_switch")
                .semantics { contentDescription = "Switch keyboard language" }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = if (uiState.language != KeyboardLanguage.ENGLISH) {
                        theme.shiftActiveContent
                    } else {
                        theme.toolbarContent
                    },
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = when (uiState.language) {
                        KeyboardLanguage.ENGLISH -> "EN"
                        KeyboardLanguage.SINHALA -> "සිං"
                        KeyboardLanguage.SINHALA_PHONETIC -> "Singlish"
                    },
                    color = if (uiState.language != KeyboardLanguage.ENGLISH) {
                        theme.shiftActiveContent
                    } else {
                        theme.toolbarContent
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (uiState.language == KeyboardLanguage.SINHALA) {
                        NotoSansSinhalaFontFamily
                    } else {
                        PlusJakartaSansFontFamily
                    }
                )
            }
        }
    }
}

@Composable
private fun SuggestionStrip(
    uiState: KeyboardUiState,
    theme: KeyboardThemePalette,
    onSuggestionClick: (String) -> Unit,
    onEmojiSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 5.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (uiState.mode == KeyboardMode.SINHALA_PHONETIC && uiState.composingWord.isNotEmpty()) {
            Surface(
                color = theme.specialKeyBackground.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxHeight()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = uiState.composingWord,
                        color = theme.keySubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = PlusJakartaSansFontFamily,
                        maxLines = 1
                    )
                }
            }
        }

        uiState.suggestions.take(3).forEachIndexed { index, word ->
            val isHighlighted =
                (uiState.shortcutExpansion != null && word == uiState.shortcutExpansion) ||
                    (uiState.autoCorrectCandidate != null && word == uiState.autoCorrectCandidate) ||
                    (uiState.mode == KeyboardMode.SINHALA_PHONETIC && index == 0)

            Surface(
                onClick = { onSuggestionClick(word) },
                shape = RoundedCornerShape(12.dp),
                color = if (isHighlighted) {
                    theme.shiftActiveBackground.copy(alpha = 0.75f)
                } else {
                    theme.keyBackground.copy(alpha = 0.72f)
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("suggestion_pill_$index")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = word,
                        color = if (isHighlighted) theme.shiftActiveContent else theme.keyText,
                        fontSize = 12.sp,
                        fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium,
                        fontFamily = if (uiState.language == KeyboardLanguage.ENGLISH) {
                            PlusJakartaSansFontFamily
                        } else {
                            NotoSansSinhalaFontFamily
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        uiState.emojiSuggestions.take(1).forEach { emoji ->
            Surface(
                onClick = { onEmojiSuggestionClick(emoji) },
                shape = RoundedCornerShape(12.dp),
                color = theme.keyBackground.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(38.dp)
                    .testTag("emoji_suggestion_0")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emoji, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun LanguagePickerOverlay(
    visible: Boolean,
    selectedLanguage: KeyboardLanguage,
    theme: KeyboardThemePalette,
    onSelectLanguage: (KeyboardLanguage) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.backgroundBottom.copy(alpha = 0.86f))
                .clickable { onDismiss() }
                .padding(16.dp)
                .testTag("language_picker_overlay")
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = theme.keyBackground,
                border = BorderStroke(1.dp, theme.keyShadow),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .shadow(12.dp, RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = null,
                                tint = theme.toolbarAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.lang_picker_title),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = theme.keyText
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close language menu",
                                tint = theme.keySubText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    KeyboardLanguage.entries.forEach { lang ->
                        val isSelected = lang == selectedLanguage
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                theme.shiftActiveBackground.copy(alpha = 0.55f)
                            } else {
                                theme.toolbarBackground
                            },
                            border = if (isSelected) BorderStroke(1.5.dp, theme.toolbarAccent) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lang_option_${lang.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(theme.specialKeyBackground)
                                    ) {
                                        Text(
                                            text = lang.shortLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = theme.specialKeyText,
                                            fontFamily = if (lang == KeyboardLanguage.SINHALA) {
                                                NotoSansSinhalaFontFamily
                                            } else {
                                                PlusJakartaSansFontFamily
                                            }
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = lang.displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = theme.keyText,
                                            fontFamily = if (lang == KeyboardLanguage.SINHALA) {
                                                NotoSansSinhalaFontFamily
                                            } else {
                                                PlusJakartaSansFontFamily
                                            }
                                        )
                                        Text(
                                            text = lang.subtitle,
                                            fontSize = 11.sp,
                                            color = theme.keySubText,
                                            fontFamily = PlusJakartaSansFontFamily
                                        )
                                    }
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = theme.toolbarAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

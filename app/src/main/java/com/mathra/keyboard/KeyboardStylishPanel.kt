package com.mathra.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

/**
 * Compact, theme-aware in-keyboard Stylish Text panel for real InputMethodService.
 * Lets users switch live English Unicode styles, insert Sinhala decorative frames,
 * copy decorated text safely, insert symbols/combos, or return to normal typing.
 */
@Composable
fun KeyboardStylishPanel(
    uiState: KeyboardUiState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    favoriteStyleIds: Set<String>,
    onSelectLiveStyle: (String) -> Unit,
    onInsertText: (String) -> Unit,
    onCopyText: (String) -> Boolean,
    onBackspace: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Styles, 1 = Sinhala, 2 = Symbols
    var copiedFlash by remember { mutableStateOf(false) }

    LaunchedEffect(copiedFlash) {
        if (copiedFlash) {
            delay(1300L)
            copiedFlash = false
        }
    }

    val activePreset = remember(uiState.activeStylishStyleId) {
        StylishTextEngine.presetById(uiState.activeStylishStyleId)
    }
    val sampleText = if (uiState.language != KeyboardLanguage.ENGLISH || selectedTab == 1) {
        "ආයුබෝවන්"
    } else {
        "Mathra"
    }
    val previewResult = remember(activePreset, sampleText) {
        activePreset?.transform?.invoke(sampleText) ?: sampleText
    }

    val gridHeight = (rowHeight * 2.95f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .testTag("keyboard_stylish_panel"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Tabs: Styles | Sinhala | Symbols
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Styles", "සිං Decor", "Symbols").forEachIndexed { idx, label ->
                val isSelected = selectedTab == idx
                Surface(
                    onClick = { selectedTab = idx },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.72f),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .testTag("kb_stylish_tab_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = if (idx == 1) NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily,
                            color = if (isSelected) theme.shiftActiveContent else theme.keyText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Quick active style bar with Insert & Copy actions
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = theme.keyBackground.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activePreset?.name ?: "Normal typing",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.toolbarAccent,
                        fontFamily = PlusJakartaSansFontFamily,
                        maxLines = 1
                    )
                    Text(
                        text = previewResult,
                        fontSize = 13.sp,
                        color = theme.keyText,
                        fontFamily = NotoSansSinhalaFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = {
                        if (onCopyText(previewResult)) copiedFlash = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = theme.specialKeyBackground,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .testTag("kb_stylish_copy_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (copiedFlash) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = "Copy styled text",
                            tint = theme.specialKeyText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (copiedFlash) "Copied" else "Copy",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.specialKeyText,
                            fontFamily = PlusJakartaSansFontFamily
                        )
                    }
                }

                Surface(
                    onClick = { onInsertText(previewResult) },
                    shape = RoundedCornerShape(10.dp),
                    color = theme.enterBackgroundTop,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .testTag("kb_stylish_insert_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Insert",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.enterContent,
                            fontFamily = PlusJakartaSansFontFamily
                        )
                    }
                }
            }
        }

        // Scrollable content area
        when (selectedTab) {
            0 -> {
                val orderedPresets = remember(favoriteStyleIds) {
                    val live = StylishTextEngine.liveTypingPresets
                    val favs = live.filter { it.id in favoriteStyleIds }
                    val rest = live.filterNot { it.id in favoriteStyleIds }
                    favs + rest
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.keyBackground.copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    item {
                        val isNormal = uiState.activeStylishStyleId == StylishTextEngine.STYLE_PLAIN_ID
                        StylePresetMiniTile(
                            title = "Normal",
                            sample = "Mathra",
                            selected = isNormal,
                            isFavorite = false,
                            theme = theme,
                            onClick = { onSelectLiveStyle(StylishTextEngine.STYLE_PLAIN_ID) },
                            testTag = "kb_style_plain"
                        )
                    }
                    items(orderedPresets, key = { it.id }) { preset ->
                        val isActive = preset.id == uiState.activeStylishStyleId
                        StylePresetMiniTile(
                            title = preset.name,
                            sample = preset.preview("Mathra"),
                            selected = isActive,
                            isFavorite = preset.id in favoriteStyleIds,
                            theme = theme,
                            onClick = { onSelectLiveStyle(preset.id) },
                            testTag = "kb_style_${preset.id}"
                        )
                    }
                }
            }

            1 -> {
                val sinhalaPresets = remember {
                    StylishTextEngine.presets.filter {
                        it.category == StylishCategory.SINHALA || it.category == StylishCategory.CUTE
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.keyBackground.copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    items(sinhalaPresets, key = { it.id }) { preset ->
                        val decorated = preset.preview("ආයුබෝවන්")
                        Surface(
                            onClick = { onInsertText(decorated) },
                            shape = RoundedCornerShape(11.dp),
                            color = theme.keyBackground.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kb_si_decor_${preset.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = decorated,
                                    fontSize = 12.sp,
                                    color = theme.keyText,
                                    fontFamily = NotoSansSinhalaFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap to insert · ${preset.name}",
                                    fontSize = 9.sp,
                                    color = theme.keySubText,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val quickSymbols = remember {
                    StylishCatalog.symbolCollections.flatMap { it.symbols.take(5) }.distinct()
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    contentPadding = PaddingValues(2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(theme.keyBackground.copy(alpha = 0.45f))
                        .padding(6.dp)
                ) {
                    items(quickSymbols) { sym ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.keyBackground.copy(alpha = 0.72f))
                                .clickable { onInsertText(sym) }
                                .semantics { contentDescription = "Insert symbol $sym" }
                        ) {
                            Text(
                                text = sym,
                                fontSize = 17.sp,
                                color = theme.keyText,
                                fontFamily = NotoSansSinhalaFontFamily
                            )
                        }
                    }
                }
            }
        }

        // Bottom control row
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
                    .weight(1.8f)
                    .testTag("stylish_back_to_abc")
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
                        fontSize = 13.sp,
                        fontFamily = PlusJakartaSansFontFamily
                    )
                }
            }

            Surface(
                onClick = { onSelectLiveStyle(StylishTextEngine.STYLE_PLAIN_ID) },
                shape = RoundedCornerShape(11.dp),
                color = theme.keyBackground.copy(alpha = 0.85f),
                modifier = Modifier
                    .height(42.dp)
                    .weight(2.2f)
                    .testTag("stylish_reset_normal")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Normal Mode",
                        color = theme.keyText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        fontFamily = PlusJakartaSansFontFamily
                    )
                }
            }

            Surface(
                onClick = onBackspace,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier
                    .height(42.dp)
                    .weight(1.2f)
                    .testTag("stylish_backspace")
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

@Composable
private fun StylePresetMiniTile(
    title: String,
    sample: String,
    selected: Boolean,
    isFavorite: Boolean,
    theme: KeyboardThemePalette,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) theme.toolbarAccent else theme.keyShadow.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = sample,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selected) theme.shiftActiveContent else theme.keyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isFavorite) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Favorite style",
                        tint = theme.toolbarAccent,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
            Text(
                text = title,
                fontSize = 9.sp,
                color = if (selected) theme.shiftActiveContent.copy(alpha = 0.85f) else theme.keySubText,
                fontFamily = PlusJakartaSansFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.mathra.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

private const val TAB_RECENT = "recent"
private const val TAB_FAV = "fav"
private const val TAB_FREQ = "freq"
private const val TAB_COMBOS = "combos"

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdvancedEmojiPanel(
    uiState: KeyboardUiState,
    smartState: SmartFeaturesState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onEmojiClick: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit,
    onSelectSkinTone: (EmojiSkinTone) -> Unit,
    onBackspace: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(EmojiCatalog.categories.first().id) }
    var searchQuery by remember { mutableStateOf("") }
    var showSkinPicker by remember { mutableStateOf(false) }

    val gridHeight = (rowHeight * 2.8f).coerceAtLeast(132.dp)
    val tabs = remember {
        listOf(
            Triple(TAB_RECENT, "🕒", "Recent"),
            Triple(TAB_FAV, "⭐", "Fav"),
            Triple(TAB_FREQ, "🔥", "Top"),
            Triple(TAB_COMBOS, "✨", "Combos")
        ) + EmojiCatalog.categories.map { Triple(it.id, it.icon, it.title) }
    }

    val displayedEmojis = remember(searchQuery, selectedTab, smartState) {
        when {
            searchQuery.isNotBlank() -> EmojiCatalog.search(searchQuery, smartState.selectedSkinTone)
            selectedTab == TAB_RECENT -> smartState.recentEmojis
            selectedTab == TAB_FAV -> smartState.favoriteEmojis.toList()
            selectedTab == TAB_FREQ -> smartState.frequentlyUsedEmojis
            else -> EmojiCatalog.allEntriesForCategory(selectedTab, smartState.selectedSkinTone)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Custom quick-access emoji toolbar + search input + skin-tone toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = theme.keyBackground.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search emojis",
                        tint = theme.keySubText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search emoji (love, teddy, සිං)…",
                                fontSize = 11.sp,
                                color = theme.keySubText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = theme.keyText,
                                fontSize = 12.sp,
                                fontFamily = PlusJakartaSansFontFamily
                            ),
                            cursorBrush = SolidColor(theme.toolbarAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emoji_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(24.dp)
                                .clickable { searchQuery = "" }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = theme.keySubText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = { showSkinPicker = !showSkinPicker },
                shape = RoundedCornerShape(12.dp),
                color = if (showSkinPicker) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.85f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(36.dp)
                    .testTag("emoji_skin_tone_toggle")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(text = smartState.selectedSkinTone.swatch, fontSize = 16.sp)
                }
            }
        }

        if (showSkinPicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.keyBackground.copy(alpha = 0.78f))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EmojiSkinTone.entries.forEach { tone ->
                    val selected = tone == smartState.selectedSkinTone
                    Surface(
                        onClick = {
                            onSelectSkinTone(tone)
                            showSkinPicker = false
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) theme.shiftActiveBackground else theme.toolbarBackground.copy(alpha = 0.4f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .testTag("skin_tone_${tone.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = tone.swatch, fontSize = 18.sp)
                        }
                    }
                }
            }
        } else {
            // Custom emoji toolbar favorites row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                smartState.emojiToolbarFavorites.forEach { fav ->
                    Surface(
                        onClick = { onEmojiClick(fav) },
                        shape = RoundedCornerShape(10.dp),
                        color = theme.keyBackground.copy(alpha = 0.65f),
                        modifier = Modifier.minimumInteractiveComponentSize().size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = fav, fontSize = 17.sp)
                        }
                    }
                }
            }
        }

        // Category pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            tabs.forEach { (id, icon, title) ->
                val isSelected = searchQuery.isBlank() && selectedTab == id
                Surface(
                    onClick = {
                        searchQuery = ""
                        selectedTab = id
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.7f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .testTag("emoji_cat_$id")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Text(text = icon, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = if (isSelected) theme.shiftActiveContent else theme.keyText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Main grid (combos or emojis)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.keyBackground.copy(alpha = 0.55f))
                .padding(6.dp)
        ) {
            if (searchQuery.isBlank() && selectedTab == TAB_COMBOS) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(EmojiCatalog.combinations) { combo ->
                        Surface(
                            onClick = { onEmojiClick(combo.combo) },
                            shape = RoundedCornerShape(12.dp),
                            color = theme.keyBackground.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = combo.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.keyText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(text = combo.combo, fontSize = 14.sp)
                            }
                        }
                    }
                }
            } else if (displayedEmojis.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(gridHeight)) {
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "No matching emoji found"
                            selectedTab == TAB_RECENT -> "Tap any emoji to build your history"
                            selectedTab == TAB_FREQ -> "Your most used emojis appear here"
                            else -> "Long-press any emoji to favorite"
                        },
                        fontSize = 12.sp,
                        color = theme.keySubText
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(8),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    items(displayedEmojis) { emoji ->
                        val isFav = emoji in smartState.favoriteEmojis
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isFav) theme.toolbarAccent.copy(alpha = 0.14f)
                                    else theme.keyBackground.copy(alpha = 0.0f)
                                )
                                .combinedClickable(
                                    onClick = { onEmojiClick(emoji) },
                                    onLongClick = { onToggleFavoriteEmoji(emoji) }
                                )
                                .semantics { contentDescription = "Insert emoji $emoji. Hold to favorite." }
                        ) {
                            Text(text = emoji, fontSize = 21.sp)
                        }
                    }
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
                    .height(40.dp)
                    .weight(1.5f)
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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (uiState.language == KeyboardLanguage.SINHALA) {
                            NotoSansSinhalaFontFamily
                        } else {
                            PlusJakartaSansFontFamily
                        }
                    )
                }
            }
            Text(
                text = "Hold emoji to ⭐ favorite",
                fontSize = 10.sp,
                color = theme.keySubText,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.weight(1.2f))
            Surface(
                onClick = onBackspace,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier
                    .height(40.dp)
                    .width(56.dp)
                    .testTag("emoji_backspace")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = stringResource(R.string.cd_key_backspace),
                        tint = theme.specialKeyText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

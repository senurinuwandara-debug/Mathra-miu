package com.mathra.keyboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.mathra.keyboard.StylishCategory
import com.mathra.keyboard.StylishPreset
import com.mathra.keyboard.StylishStoreState
import com.mathra.keyboard.StylishTextEngine

@Composable
fun StylishStudioScreen(
    stylishState: StylishStoreState,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onToggleFavoriteStyle: (String) -> Unit,
    onToggleFavoriteSymbol: (String) -> Unit,
    onToggleFavoriteTemplate: (String) -> Unit,
    onSelectKeyboardStyle: (String) -> Unit,
    onRecordRecentStyle: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0=Generator, 1=Symbols, 2=Templates, 3=Favorites
    var inputText by rememberSaveable { mutableStateOf("Mathra Keyboard") }
    var selectedStyleId by rememberSaveable { mutableStateOf("bold_serif") }
    var selectedCategory by rememberSaveable { mutableStateOf(StylishCategory.ALL) }
    var styleSearch by rememberSaveable { mutableStateOf("") }
    var showRecentOnly by rememberSaveable { mutableStateOf(false) }

    val tabs = listOf("Generator", "Symbols", "Templates", "Favorites")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.stylish_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${StylishTextEngine.presets.size} styles · 12 symbol packs · 10 template sets",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Unicode",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Segmented tab row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val selected = activeTab == idx
                        Surface(
                            onClick = { activeTab = idx },
                            shape = RoundedCornerShape(50),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("stylish_tab_${label.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = PlusJakartaSansFontFamily,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "stylish_tab_content"
            ) { tab ->
                when (tab) {
                    0 -> GeneratorTabContent(
                        inputText = inputText,
                        selectedStyleId = selectedStyleId,
                        selectedCategory = selectedCategory,
                        searchQuery = styleSearch,
                        showRecentOnly = showRecentOnly,
                        stylishState = stylishState,
                        contentPadding = contentPadding,
                        onInputChange = { inputText = it },
                        onClearInput = { inputText = "" },
                        onSelectStyle = { id ->
                            selectedStyleId = id
                            onRecordRecentStyle(id)
                        },
                        onSelectCategory = { cat ->
                            showRecentOnly = false
                            selectedCategory = cat
                        },
                        onToggleRecent = { showRecentOnly = !showRecentOnly },
                        onSearchChange = { styleSearch = it },
                        onCopy = onCopyText,
                        onShare = onShareText,
                        onToggleFavorite = onToggleFavoriteStyle,
                        onUseOnKeyboard = { id ->
                            onSelectKeyboardStyle(id)
                        }
                    )

                    1 -> SymbolsTabContent(
                        favoriteSymbols = stylishState.favoriteSymbols,
                        contentPadding = contentPadding,
                        onCopySymbol = onCopyText,
                        onToggleFavorite = onToggleFavoriteSymbol
                    )

                    2 -> TemplatesTabContent(
                        favoriteTemplates = stylishState.favoriteTemplates,
                        contentPadding = contentPadding,
                        onCopyTemplate = onCopyText,
                        onShareTemplate = onShareText,
                        onToggleFavorite = onToggleFavoriteTemplate
                    )

                    else -> FavoritesTabContent(
                        inputText = inputText,
                        stylishState = stylishState,
                        contentPadding = contentPadding,
                        onCopy = onCopyText,
                        onShare = onShareText,
                        onToggleFavoriteStyle = onToggleFavoriteStyle,
                        onToggleFavoriteSymbol = onToggleFavoriteSymbol,
                        onToggleFavoriteTemplate = onToggleFavoriteTemplate,
                        onSelectStyle = { id ->
                            selectedStyleId = id
                            onRecordRecentStyle(id)
                            activeTab = 0
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GeneratorTabContent(
    inputText: String,
    selectedStyleId: String,
    selectedCategory: StylishCategory,
    searchQuery: String,
    showRecentOnly: Boolean,
    stylishState: StylishStoreState,
    contentPadding: PaddingValues,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onSelectStyle: (String) -> Unit,
    onSelectCategory: (StylishCategory) -> Unit,
    onToggleRecent: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onUseOnKeyboard: (String) -> Unit
) {
    val selectedPreset = remember(selectedStyleId) {
        StylishTextEngine.presetById(selectedStyleId) ?: StylishTextEngine.presets.first()
    }
    val effectiveInput = inputText.ifBlank {
        if (selectedPreset.category == StylishCategory.SINHALA) "ආයුබෝවන්" else "Mathra"
    }
    val liveOutput = remember(selectedPreset, effectiveInput) {
        selectedPreset.transform(effectiveInput)
    }

    val filteredPresets = remember(selectedCategory, searchQuery, showRecentOnly, stylishState.recentStyleIds) {
        if (showRecentOnly) {
            stylishState.recentStyleIds.mapNotNull { StylishTextEngine.presetById(it) }
        } else {
            StylishTextEngine.filterPresets(searchQuery, selectedCategory)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 6.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Input box + quick samples
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    label = { Text("Enter English or සිංහල text") },
                    placeholder = { Text("Type your name, bio, or quote…") },
                    trailingIcon = {
                        if (inputText.isNotEmpty()) {
                            IconButton(
                                onClick = onClearInput,
                                modifier = Modifier.testTag("stylish_clear_input_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear text",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stylish_input_field")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Mathra", "Good Vibes", "2026", "ආයුබෝවන්", "සුභ දවසක්").forEach { sample ->
                        Surface(
                            onClick = { onInputChange(sample) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = sample,
                                fontSize = 12.sp,
                                fontFamily = NotoSansSinhalaFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active preview card
        item {
            val isFav = selectedPreset.id in stylishState.favoriteStyleIds
            val isActiveOnKb = selectedPreset.id == stylishState.activeKeyboardStyleId
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedPreset.name,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedPreset.description,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(selectedPreset.id) },
                            modifier = Modifier.testTag("stylish_preview_fav_button")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFav) "Remove from favorites" else "Save to favorites",
                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = liveOutput,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = NotoSansSinhalaFontFamily,
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("stylish_live_preview_text")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCopy(liveOutput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("stylish_copy_preview_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Copy")
                        }
                        OutlinedButton(
                            onClick = { onShare(liveOutput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("stylish_share_preview_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Share")
                        }
                    }

                    if (selectedPreset.supportsLiveTyping) {
                        OutlinedButton(
                            onClick = {
                                onUseOnKeyboard(
                                    if (isActiveOnKb) StylishTextEngine.STYLE_PLAIN_ID else selectedPreset.id
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("stylish_use_on_keyboard_button")
                        ) {
                            Icon(Icons.Filled.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                if (isActiveOnKb) "Active on Keyboard · Tap to turn off" else "Use Live on Keyboard (English)"
                            )
                        }
                    }
                }
            }
        }

        // Honest Unicode disclosure
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.stylish_unicode_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Search + category chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search 60 styles (bold, sinhala, gothic…)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stylish_search_field")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onToggleRecent,
                        shape = RoundedCornerShape(50),
                        color = if (showRecentOnly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = if (showRecentOnly) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Recent",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showRecentOnly) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    StylishCategory.entries.forEach { category ->
                        val isSelected = !showRecentOnly && selectedCategory == category
                        Surface(
                            onClick = { onSelectCategory(category) },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("stylish_cat_${category.name.lowercase()}")
                        ) {
                            Text(
                                text = category.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Preset cards
        items(filteredPresets, key = { it.id }) { preset ->
            StylishPresetCard(
                preset = preset,
                sampleText = inputText,
                selected = preset.id == selectedStyleId,
                isFavorite = preset.id in stylishState.favoriteStyleIds,
                onSelect = { onSelectStyle(preset.id) },
                onCopy = {
                    onSelectStyle(preset.id)
                    onCopy(preset.preview(inputText))
                },
                onShare = { onShare(preset.preview(inputText)) },
                onToggleFavorite = { onToggleFavorite(preset.id) }
            )
        }
    }
}

@Composable
private fun StylishPresetCard(
    preset: StylishPreset,
    sampleText: String,
    selected: Boolean,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val result = remember(preset, sampleText) { preset.preview(sampleText) }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stylish_preset_${preset.id}")
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (preset.supportsLiveTyping) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Live",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite ${preset.name}",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share ${preset.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy ${preset.name}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = result,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = NotoSansSinhalaFontFamily,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}

@Composable
private fun FavoritesTabContent(
    inputText: String,
    stylishState: StylishStoreState,
    contentPadding: PaddingValues,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleFavoriteStyle: (String) -> Unit,
    onToggleFavoriteSymbol: (String) -> Unit,
    onToggleFavoriteTemplate: (String) -> Unit,
    onSelectStyle: (String) -> Unit
) {
    val favPresets = remember(stylishState.favoriteStyleIds) {
        StylishTextEngine.presets.filter { it.id in stylishState.favoriteStyleIds }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Favorite Styles (${favPresets.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (favPresets.isEmpty()) {
            item {
                EmptyFavoriteCard("Tap the heart icon on any text style to save it here.")
            }
        } else {
            items(favPresets, key = { it.id }) { preset ->
                StylishPresetCard(
                    preset = preset,
                    sampleText = inputText,
                    selected = false,
                    isFavorite = true,
                    onSelect = { onSelectStyle(preset.id) },
                    onCopy = { onCopy(preset.preview(inputText)) },
                    onShare = { onShare(preset.preview(inputText)) },
                    onToggleFavorite = { onToggleFavoriteStyle(preset.id) }
                )
            }
        }

        item {
            Text(
                text = "Favorite Symbols (${stylishState.favoriteSymbols.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        if (stylishState.favoriteSymbols.isEmpty()) {
            item {
                EmptyFavoriteCard("Long-press or tap heart on symbols to keep them handy.")
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stylishState.favoriteSymbols.forEach { sym ->
                        Surface(
                            onClick = { onCopy(sym) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = 2.dp)
                            ) {
                                Text(text = sym, fontSize = 18.sp, fontFamily = NotoSansSinhalaFontFamily)
                                IconButton(onClick = { onToggleFavoriteSymbol(sym) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Remove favorite symbol",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Saved Templates (${stylishState.favoriteTemplates.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        if (stylishState.favoriteTemplates.isEmpty()) {
            item {
                EmptyFavoriteCard("Save bios, quotes, or wishes from the Templates tab.")
            }
        } else {
            items(stylishState.favoriteTemplates.toList()) { template ->
                TemplateItemCard(
                    text = template,
                    isFavorite = true,
                    onCopy = { onCopy(template) },
                    onShare = { onShare(template) },
                    onToggleFavorite = { onToggleFavoriteTemplate(template) }
                )
            }
        }
    }
}

@Composable
private fun EmptyFavoriteCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}

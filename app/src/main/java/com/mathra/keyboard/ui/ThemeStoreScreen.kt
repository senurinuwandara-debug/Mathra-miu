package com.mathra.keyboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.mathra.keyboard.KeyboardActions
import com.mathra.keyboard.KeyboardBitmapCache
import com.mathra.keyboard.KeyboardSettings
import com.mathra.keyboard.KeyboardThemePalette
import com.mathra.keyboard.ThemeAnimationType
import com.mathra.keyboard.ThemeCategory
import com.mathra.keyboard.ThemeManager
import com.mathra.keyboard.ThemeStoreState
import com.mathra.keyboard.ThemeTag

enum class StoreFilter(val label: String) {
    ALL("All"),
    FEATURED("Featured"),
    TRENDING("Trending"),
    NEW("New"),
    POPULAR("Popular"),
    FREE("Free"),
    FAVORITES("Favorites"),
    INSTALLED("Installed"),
    RECENT("Recent")
}

@Composable
fun ThemeStoreScreen(
    themeStoreState: ThemeStoreState,
    settings: KeyboardSettings,
    previewActions: KeyboardActions,
    onApplyTheme: (String) -> Unit,
    onDownloadTheme: (KeyboardThemePalette) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenEditor: (KeyboardThemePalette?) -> Unit,
    onRenameCustomTheme: (String, String) -> Unit,
    onDuplicateCustomTheme: (KeyboardThemePalette) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(StoreFilter.ALL) }
    var selectedCategory by rememberSaveable { mutableStateOf<ThemeCategory?>(null) }
    var previewingTheme by remember { mutableStateOf<KeyboardThemePalette?>(null) }
    var renamingTheme by remember { mutableStateOf<KeyboardThemePalette?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val filteredThemes = remember(
        themeStoreState.allAvailableThemes,
        themeStoreState.favoriteThemeIds,
        themeStoreState.installedThemeIds,
        themeStoreState.recentThemeIds,
        searchQuery,
        selectedFilter,
        selectedCategory
    ) {
        val base = when (selectedFilter) {
            StoreFilter.ALL -> themeStoreState.allAvailableThemes
            StoreFilter.FEATURED -> themeStoreState.allAvailableThemes.filter { ThemeTag.FEATURED in it.tags }
            StoreFilter.TRENDING -> themeStoreState.allAvailableThemes.filter { ThemeTag.TRENDING in it.tags }
            StoreFilter.NEW -> themeStoreState.allAvailableThemes.filter { ThemeTag.NEW in it.tags }
            StoreFilter.POPULAR -> themeStoreState.allAvailableThemes.filter { ThemeTag.POPULAR in it.tags }
            StoreFilter.FREE -> themeStoreState.allAvailableThemes.filter { ThemeTag.FREE in it.tags }
            StoreFilter.FAVORITES -> themeStoreState.allAvailableThemes.filter { it.id in themeStoreState.favoriteThemeIds }
            StoreFilter.INSTALLED -> themeStoreState.allAvailableThemes.filter { it.id in themeStoreState.installedThemeIds }
            StoreFilter.RECENT -> themeStoreState.recentThemeIds.mapNotNull { rid ->
                themeStoreState.allAvailableThemes.firstOrNull { it.id == rid }
            }
        }
        val byCategory = if (selectedCategory != null) {
            base.filter { it.category == selectedCategory }
        } else {
            base
        }
        ThemeManager.searchThemes(searchQuery, byCategory)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Theme Store",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${themeStoreState.allAvailableThemes.size} themes · ${themeStoreState.installedThemeIds.size} installed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onOpenEditor(null) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_custom_theme_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Create", maxLines = 1)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Teddy, RGB, iOS, Galaxy…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search themes")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_search_input")
                    )

                    // Collection filters (Featured, Trending, New, Popular, Free, Favorites, Installed, Recent)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StoreFilter.entries.forEach { filter ->
                            val selected = filter == selectedFilter
                            Surface(
                                onClick = { selectedFilter = filter },
                                shape = RoundedCornerShape(50),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                            ) {
                                Text(
                                    text = filter.label,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Categories row (Teddy, 3D Cartoon, iOS Style, Gaming RGB, Aesthetic, Classic, My Themes)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { selectedCategory = null },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedCategory == null) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            modifier = Modifier.testTag("cat_all")
                        ) {
                            Text(
                                text = "All Packs",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedCategory == null) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        ThemeCategory.entries.forEach { category ->
                            val isSelected = selectedCategory == category
                            Surface(
                                onClick = {
                                    selectedCategory = if (isSelected) null else category
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier.testTag("cat_${category.name.lowercase()}")
                            ) {
                                Text(
                                    text = "${category.badgeEmoji} ${category.displayName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (filteredThemes.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🧸", fontSize = 32.sp)
                            Text(
                                text = "No themes match this filter",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Try clearing search or switch to All Themes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedFilter = StoreFilter.ALL
                                    selectedCategory = null
                                }
                            ) {
                                Text("Reset filters")
                            }
                        }
                    }
                }
            } else {
                items(filteredThemes, key = { it.id }) { theme ->
                    val isSelected = theme.id == themeStoreState.selectedThemeId
                    val isFav = theme.id in themeStoreState.favoriteThemeIds
                    val isInstalled = theme.id in themeStoreState.installedThemeIds

                    ThemeStoreCard(
                        theme = theme,
                        isActive = isSelected,
                        isFavorite = isFav,
                        isInstalled = isInstalled,
                        onClick = { previewingTheme = theme },
                        onToggleFavorite = { onToggleFavorite(theme.id) },
                        onEdit = if (theme.isCustom) ({ onOpenEditor(theme) }) else null,
                        onRename = if (theme.isCustom) ({
                            renameDraft = theme.name
                            renamingTheme = theme
                        }) else null,
                        onDuplicate = if (theme.isCustom) ({ onDuplicateCustomTheme(theme) }) else null,
                        onDelete = if (theme.isCustom) ({ onDeleteCustomTheme(theme.id) }) else null
                    )
                }
            }
        }

        // Interactive Theme Preview Modal Sheet
        val sheetTheme = previewingTheme
        if (sheetTheme != null) {
            ThemePreviewSheet(
                theme = sheetTheme,
                isActive = sheetTheme.id == themeStoreState.selectedThemeId,
                isInstalled = sheetTheme.id in themeStoreState.installedThemeIds,
                isFavorite = sheetTheme.id in themeStoreState.favoriteThemeIds,
                settings = settings,
                themeStoreState = themeStoreState,
                actions = previewActions,
                onApply = {
                    onApplyTheme(sheetTheme.id)
                    previewingTheme = null
                },
                onDownload = {
                    onDownloadTheme(sheetTheme)
                },
                onToggleFavorite = {
                    onToggleFavorite(sheetTheme.id)
                },
                onCustomizeCopy = {
                    previewingTheme = null
                    onOpenEditor(sheetTheme)
                },
                onDismiss = { previewingTheme = null }
            )
        }

        // Rename Custom Theme Dialog
        val toRename = renamingTheme
        if (toRename != null) {
            AlertDialog(
                onDismissRequest = { renamingTheme = null },
                title = { Text("Rename Theme") },
                text = {
                    OutlinedTextField(
                        value = renameDraft,
                        onValueChange = { renameDraft = it.take(32) },
                        singleLine = true,
                        label = { Text("Theme name") }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onRenameCustomTheme(toRename.id, renameDraft)
                            renamingTheme = null
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { renamingTheme = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun ThemeStoreCard(
    theme: KeyboardThemePalette,
    isActive: Boolean,
    isFavorite: Boolean,
    isInstalled: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: (() -> Unit)?,
    onRename: (() -> Unit)?,
    onDuplicate: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val customBitmap = remember(theme.backgroundImagePath) {
        KeyboardBitmapCache.loadBackground(theme.backgroundImagePath, maxWidthPx = 480, maxHeightPx = 280)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_theme_card_${theme.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(theme.backgroundTop, theme.backgroundBottom)))
            ) {
                if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (theme.backgroundImageRes != null) {
                    Image(
                        painter = painterResource(id = theme.backgroundImageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Miniature keyboard keycap silhouette
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    val keyShape = RoundedCornerShape((theme.keyCornerRadiusDp * 0.45f).coerceIn(3f, 8f).dp)
                    val keyBg = theme.keyBackground.copy(alpha = theme.keyAlpha.coerceIn(0.4f, 1f))
                    val borderMod = if (theme.keyBorderWidthDp > 0f) {
                        Modifier.border(0.8.dp, theme.keyBorderColor, keyShape)
                    } else {
                        Modifier
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        repeat(6) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(17.dp)
                                    .clip(keyShape)
                                    .background(keyBg)
                                    .then(borderMod)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .height(17.dp)
                                .clip(keyShape)
                                .background(theme.specialKeyBackground.copy(alpha = theme.keyAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .weight(2.8f)
                                .height(17.dp)
                                .clip(keyShape)
                                .background(keyBg)
                                .then(borderMod)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .height(17.dp)
                                .clip(keyShape)
                                .background(theme.enterBackgroundTop)
                        )
                    }
                }

                // Top badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 2.dp, top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (theme.animationType != ThemeAnimationType.NONE) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "Live",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("fav_btn_${theme.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                            tint = if (isFavorite) Color(0xFFFF4D79) else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = theme.category.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    when {
                        isActive -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Active",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        isInstalled -> Text(
                            text = "Installed",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        else -> Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Free",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (theme.isCustom && onEdit != null && onRename != null && onDuplicate != null && onDelete != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit custom theme", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onRename) {
                        Text("Aa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDuplicate) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate custom theme", modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete custom theme",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

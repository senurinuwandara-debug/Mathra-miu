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
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyboardStickerPanel(
    uiState: KeyboardUiState,
    smartState: SmartFeaturesState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onSelectSticker: (StickerItem) -> Unit,
    onToggleFavoriteSticker: (String) -> Unit,
    onReturnToLetters: () -> Unit
) {
    var selectedPackId by remember { mutableStateOf(StickerCatalog.packs.first().id) }
    val gridHeight = (rowHeight * 3.1f).coerceAtLeast(150.dp)

    val stickers = remember(selectedPackId, smartState.recentStickers, smartState.favoriteStickers) {
        when (selectedPackId) {
            "recent" -> smartState.recentStickers.mapNotNull { StickerCatalog.findById(it) }
            "fav" -> smartState.favoriteStickers.mapNotNull { StickerCatalog.findById(it) }
            else -> StickerCatalog.packs.firstOrNull { it.id == selectedPackId }?.stickers.orEmpty()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val allTabs = listOf(
                Triple("fav", "⭐", "Fav"),
                Triple("recent", "🕒", "Recent")
            ) + StickerCatalog.packs.map { Triple(it.id, it.icon, it.title) }

            allTabs.forEach { (id, icon, title) ->
                val selected = selectedPackId == id
                Surface(
                    onClick = { selectedPackId = id },
                    shape = RoundedCornerShape(50),
                    color = if (selected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.72f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .testTag("sticker_pack_$id")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(text = icon, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) theme.shiftActiveContent else theme.keyText,
                            fontFamily = if (id == "sinhala") NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.keyBackground.copy(alpha = 0.55f))
                .padding(6.dp)
        ) {
            if (stickers.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(gridHeight)) {
                    Text(
                        text = "No stickers here yet. Hold any sticker to ⭐ favorite.",
                        fontSize = 12.sp,
                        color = theme.keySubText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(stickers, key = { it.id }) { sticker ->
                        val isFav = sticker.id in smartState.favoriteStickers
                        Box(
                            modifier = Modifier
                                .height(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(sticker.bgTopHex), Color(sticker.bgBottomHex))
                                    )
                                )
                                .combinedClickable(
                                    onClick = { onSelectSticker(sticker) },
                                    onLongClick = { onToggleFavoriteSticker(sticker.id) }
                                )
                                .padding(6.dp)
                                .testTag("sticker_item_${sticker.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = Color(sticker.accentHex).copy(alpha = if (isFav) 0.95f else 0.4f),
                                modifier = Modifier
                                    .size(13.dp)
                                    .align(Alignment.TopEnd)
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Text(text = sticker.emojiArt, fontSize = 30.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(sticker.accentHex))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = sticker.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = if (sticker.packId == "sinhala") {
                                            NotoSansSinhalaFontFamily
                                        } else {
                                            PlusJakartaSansFontFamily
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onReturnToLetters,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier
                    .height(38.dp)
                    .width(74.dp)
                    .testTag("sticker_back_to_abc")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (uiState.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
                        color = theme.specialKeyText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = "Inserts directly where supported, or opens Share",
                fontSize = 10.sp,
                color = theme.keySubText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KeyboardGifPanel(
    uiState: KeyboardUiState,
    smartState: SmartFeaturesState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onToggleOnlineGif: (Boolean) -> Unit,
    onShareGif: (GifItem) -> Unit,
    onToggleFavoriteGif: (GifItem) -> Unit,
    onReturnToLetters: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Trending") }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var fetchResult by remember { mutableStateOf<GifFetchResult?>(null) }
    val scope = rememberCoroutineScope()
    val gridHeight = (rowHeight * 2.9f).coerceAtLeast(138.dp)

    LaunchedEffect(selectedCategory, smartState.onlineGifEnabled) {
        if (selectedCategory == "Fav" || selectedCategory == "Recent") return@LaunchedEffect
        isLoading = true
        fetchResult = GifProviderClient.fetchGifs(
            query = searchQuery,
            category = selectedCategory,
            onlineEnabled = smartState.onlineGifEnabled
        )
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = theme.keyBackground.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = theme.keySubText, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text("Search Tenor GIFs…", fontSize = 11.sp, color = theme.keySubText)
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = theme.keyText, fontSize = 12.sp),
                            cursorBrush = SolidColor(theme.toolbarAccent),
                            modifier = Modifier.fillMaxWidth().testTag("gif_search_input")
                        )
                    }
                }
            }
            Surface(
                onClick = {
                    scope.launch {
                        isLoading = true
                        fetchResult = GifProviderClient.fetchGifs(
                            query = searchQuery,
                            category = selectedCategory,
                            onlineEnabled = smartState.onlineGifEnabled
                        )
                        isLoading = false
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = theme.toolbarAccent,
                modifier = Modifier.minimumInteractiveComponentSize().height(36.dp).testTag("gif_search_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Text("Go", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            (listOf("Fav", "Recent") + GifProviderClient.categories).forEach { cat ->
                val selected = cat == selectedCategory
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(50),
                    color = if (selected) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.72f),
                    modifier = Modifier.minimumInteractiveComponentSize().height(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) theme.shiftActiveContent else theme.keyText
                        )
                    }
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.keyBackground.copy(alpha = 0.58f))
                .padding(8.dp)
        ) {
            when {
                selectedCategory == "Fav" || selectedCategory == "Recent" -> {
                    val saved = if (selectedCategory == "Fav") smartState.favoriteGifs else smartState.recentGifs
                    if (saved.isEmpty()) {
                        Text(
                            text = "No ${selectedCategory.lowercase()} GIFs yet.",
                            fontSize = 12.sp,
                            color = theme.keySubText
                        )
                    } else {
                        GifResultGrid(saved, smartState, theme, onShareGif, onToggleFavoriteGif)
                    }
                }

                isLoading -> CircularProgressIndicator(color = theme.toolbarAccent, modifier = Modifier.size(28.dp))

                fetchResult is GifFetchResult.Success -> {
                    val items = (fetchResult as GifFetchResult.Success).items
                    if (items.isEmpty()) {
                        Text("No GIFs found for that query.", fontSize = 12.sp, color = theme.keySubText)
                    } else {
                        GifResultGrid(items, smartState, theme, onShareGif, onToggleFavoriteGif)
                    }
                }

                else -> {
                    val msg = when (val r = fetchResult) {
                        is GifFetchResult.Disabled -> r.message
                        is GifFetchResult.ApiKeyMissing -> r.message
                        is GifFetchResult.Error -> r.message
                        else -> "Optional online GIF search is ready."
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = theme.toolbarAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = msg,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = theme.keyText,
                            textAlign = TextAlign.Center
                        )
                        if (!smartState.onlineGifEnabled) {
                            Button(
                                onClick = { onToggleOnlineGif(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = theme.toolbarAccent),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(34.dp).testTag("gif_enable_online_button")
                            ) {
                                Text("Enable Online GIF Search", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onReturnToLetters,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier.height(38.dp).width(74.dp).testTag("gif_back_to_abc")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (uiState.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
                        color = theme.specialKeyText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = if (GifProviderClient.isApiKeyConfigured()) "Provider: Tenor API v2" else "Offline · No live results faked",
                fontSize = 10.sp,
                color = theme.keySubText
            )
        }
    }
}

@Composable
private fun GifResultGrid(
    items: List<GifItem>,
    smartState: SmartFeaturesState,
    theme: KeyboardThemePalette,
    onShareGif: (GifItem) -> Unit,
    onToggleFavoriteGif: (GifItem) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(items, key = { it.id }) { gif ->
            val isFav = smartState.favoriteGifs.any { it.id == gif.id }
            Surface(
                onClick = { onShareGif(gif) },
                shape = RoundedCornerShape(12.dp),
                color = theme.keyBackground.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.4f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = gif.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.keyText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = gif.category,
                            fontSize = 9.sp,
                            color = theme.keySubText
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleFavoriteGif(gif) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite GIF",
                                tint = theme.toolbarAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share GIF",
                            tint = theme.keySubText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

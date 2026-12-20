package com.mathra.keyboard.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathra.keyboard.KeyboardActions
import com.mathra.keyboard.KeyboardSettings
import com.mathra.keyboard.KeyboardThemePalette
import com.mathra.keyboard.KeyboardView
import com.mathra.keyboard.ThemeAnimationType
import com.mathra.keyboard.ThemeCategory
import com.mathra.keyboard.ThemeFontId
import com.mathra.keyboard.ThemeManager
import com.mathra.keyboard.ThemeStoreState
import kotlinx.coroutines.launch

private val bgColorChoices = listOf(
    Color(0xFFF6E7D6), Color(0xFFFFE4EC), Color(0xFFDFF0FF), Color(0xFFEDE4FF),
    Color(0xFFE5F0EA), Color(0xFF1A1B1E), Color(0xFF121024), Color(0xFF241A15)
)

private val keyColorChoices = listOf(
    Color(0xFFFFFFFF), Color(0xFFFFFCF7), Color(0xFFFFF0F5), Color(0xFFEDF6FF),
    Color(0xFF34363B), Color(0xFF241E38), Color(0xFF1A1D2D), Color(0xFF231F1B)
)

private val textColorChoices = listOf(
    Color(0xFF2E1E16), Color(0xFF14171D), Color(0xFF4A2233), Color(0xFF1D3652),
    Color(0xFFFFFFFF), Color(0xFFF8E9C8), Color(0xFFD9F6FF), Color(0xFFF4ECFF)
)

private val accentColorChoices = listOf(
    Color(0xFFC86D3B), Color(0xFFE3648E), Color(0xFF0A84FF), Color(0xFF8C62D6),
    Color(0xFF47886D), Color(0xFFFF3855), Color(0xFF00E5FF), Color(0xFFD9B25F)
)

@Composable
fun CustomThemeEditorScreen(
    initialTheme: KeyboardThemePalette,
    settings: KeyboardSettings,
    themeStoreState: ThemeStoreState,
    previewActions: KeyboardActions,
    onPickAndSavePhoto: suspend (Uri) -> String?,
    onSaveTheme: (KeyboardThemePalette, applyNow: Boolean) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val coroutineScope = rememberCoroutineScope()
    val uiState by previewActions.state.collectAsState()

    val isEditingExistingCustom = initialTheme.isCustom
    var themeName by remember(initialTheme.id) {
        mutableStateOf(if (isEditingExistingCustom) initialTheme.name else "My ${initialTheme.name}")
    }
    var bgTop by remember(initialTheme.id) { mutableStateOf(initialTheme.backgroundTop) }
    var bgBottom by remember(initialTheme.id) { mutableStateOf(initialTheme.backgroundBottom) }
    var keyBg by remember(initialTheme.id) { mutableStateOf(initialTheme.keyBackground) }
    var keyText by remember(initialTheme.id) { mutableStateOf(initialTheme.keyText) }
    var accent by remember(initialTheme.id) { mutableStateOf(initialTheme.toolbarAccent) }
    var borderColor by remember(initialTheme.id) { mutableStateOf(if (initialTheme.keyBorderWidthDp > 0f) initialTheme.keyBorderColor else initialTheme.toolbarAccent.copy(alpha = 0.45f)) }
    var bgImagePath by remember(initialTheme.id) { mutableStateOf(initialTheme.backgroundImagePath) }
    var cornerRadius by remember(initialTheme.id) { mutableFloatStateOf(initialTheme.keyCornerRadiusDp) }
    var keyAlpha by remember(initialTheme.id) { mutableFloatStateOf(initialTheme.keyAlpha) }
    var borderWidth by remember(initialTheme.id) { mutableFloatStateOf(initialTheme.keyBorderWidthDp) }
    var shadowDp by remember(initialTheme.id) { mutableFloatStateOf(initialTheme.keyShadowElevationDp) }
    var fontId by remember(initialTheme.id) { mutableStateOf(initialTheme.fontId) }
    var animationType by remember(initialTheme.id) { mutableStateOf(initialTheme.animationType) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val savedPath = onPickAndSavePhoto(uri)
                if (savedPath != null) {
                    bgImagePath = savedPath
                }
            }
        }
    }

    val isDarkKey = (0.299f * keyBg.red + 0.587f * keyBg.green + 0.114f * keyBg.blue) < 0.45f
    val isLightAccent = (0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue) > 0.62f

    val draftTheme = remember(
        themeName, bgTop, bgBottom, keyBg, keyText, accent, borderColor,
        bgImagePath, cornerRadius, keyAlpha, borderWidth, shadowDp, fontId, animationType
    ) {
        KeyboardThemePalette(
            id = if (isEditingExistingCustom) initialTheme.id else "",
            name = themeName.trim().ifBlank { "My Custom Theme" },
            subtitle = "Custom theme",
            isDark = isDarkKey,
            backgroundTop = bgTop,
            backgroundBottom = bgBottom,
            toolbarBackground = if (isDarkKey) bgTop.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.82f),
            toolbarContent = keyText,
            toolbarAccent = accent,
            keyBackground = keyBg,
            keyPressedBackground = accent.copy(alpha = 0.25f),
            keyShadow = if (isDarkKey) Color(0xFF0A0A0D) else bgBottom.copy(alpha = 0.85f),
            keyText = keyText,
            keySubText = keyText.copy(alpha = 0.58f),
            specialKeyBackground = if (isDarkKey) keyBg.copy(alpha = 0.72f) else accent.copy(alpha = 0.2f),
            specialKeyPressedBackground = accent.copy(alpha = 0.35f),
            specialKeyShadow = if (isDarkKey) Color(0xFF0A0A0D) else bgBottom.copy(alpha = 0.85f),
            specialKeyText = keyText,
            shiftActiveBackground = accent,
            shiftActiveContent = if (isLightAccent) Color(0xFF1A1412) else Color.White,
            enterBackgroundTop = accent,
            enterBackgroundBottom = accent.copy(alpha = 0.82f),
            enterContent = if (isLightAccent) Color(0xFF1A1412) else Color.White,
            spaceBackground = keyBg,
            popupBackground = if (isDarkKey) accent else keyText,
            popupText = if (isDarkKey) Color(0xFF141016) else Color.White,
            privateBadgeBackground = if (isDarkKey) Color(0xFF1C3F33) else Color(0xFFDDF0E6),
            privateBadgeContent = if (isDarkKey) Color(0xFFB3E8D0) else Color(0xFF1E573F),
            category = ThemeCategory.CUSTOM,
            backgroundImageRes = if (bgImagePath == null) initialTheme.backgroundImageRes else null,
            backgroundImagePath = bgImagePath,
            keyCornerRadiusDp = cornerRadius,
            keyBorderWidthDp = borderWidth,
            keyBorderColor = borderColor,
            keyAlpha = keyAlpha,
            keyShadowElevationDp = shadowDp,
            emojiButtonColor = accent,
            fontId = fontId,
            animationType = animationType,
            isCustom = true,
            preInstalled = true
        )
    }

    val resetToDefaults: () -> Unit = {
        val base = ThemeManager.teddyCream
        bgTop = base.backgroundTop
        bgBottom = base.backgroundBottom
        keyBg = base.keyBackground
        keyText = base.keyText
        accent = base.toolbarAccent
        bgImagePath = null
        cornerRadius = base.keyCornerRadiusDp
        keyAlpha = 1f
        borderWidth = 0f
        shadowDp = base.keyShadowElevationDp
        fontId = ThemeFontId.FREDOKA
        animationType = ThemeAnimationType.NONE
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Custom Theme Editor",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = resetToDefaults, modifier = Modifier.testTag("editor_reset_button")) {
                Icon(Icons.Filled.RestartAlt, contentDescription = "Reset to defaults")
            }
        }

        // Sticky live interactive preview
        KeyboardView(
            uiState = uiState,
            settings = settings,
            theme = draftTheme,
            actions = previewActions,
            applyNavigationBarPadding = false,
            showHideButton = false,
            animationsEnabled = themeStoreState.animationsEnabled,
            batterySaverMode = themeStoreState.batterySaverMode,
            animationSpeed = themeStoreState.animationSpeed,
            animationIntensity = themeStoreState.animationIntensity,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(18.dp))
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Scrollable controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = themeName,
                onValueChange = { themeName = it.take(32) },
                label = { Text("Theme Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_name_input")
            )

            // Zero-permission Photo Picker for background image
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_pick_photo_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (bgImagePath != null) "Change Photo" else "Background Photo")
                }
                if (bgImagePath != null) {
                    IconButton(onClick = { bgImagePath = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove background photo")
                    }
                }
            }

            ColorRow("Background Top", bgColorChoices, bgTop) { bgTop = it }
            ColorRow("Background Bottom", bgColorChoices, bgBottom) { bgBottom = it }
            ColorRow("Key Color", keyColorChoices, keyBg) { keyBg = it }
            ColorRow("Key Text Color", textColorChoices, keyText) { keyText = it }
            ColorRow("Accent / Enter / Emoji", accentColorChoices, accent) { accent = it }

            SliderControl("Key Corner Radius", "${cornerRadius.toInt()} dp", cornerRadius, 4f..20f) {
                cornerRadius = it
            }
            SliderControl("Key Opacity", "${(keyAlpha * 100).toInt()}%", keyAlpha, 0.35f..1f) {
                keyAlpha = it
            }
            SliderControl("Key Border Width", String.format("%.1f dp", borderWidth), borderWidth, 0f..2.5f) {
                borderWidth = it
            }
            if (borderWidth > 0.1f) {
                ColorRow("Border Color", accentColorChoices + textColorChoices.take(2), borderColor) {
                    borderColor = it
                }
            }
            SliderControl("Key Shadow Depth", String.format("%.1f dp", shadowDp), shadowDp, 0f..4.5f) {
                shadowDp = it
            }

            // Font selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Key Font", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeFontId.entries.forEach { font ->
                        val selected = font == fontId
                        Surface(
                            onClick = { fontId = font },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.testTag("editor_font_${font.name.lowercase()}")
                        ) {
                            Text(
                                text = font.displayName,
                                fontFamily = font.toFontFamily(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // Live Animation selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Live Animation", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeAnimationType.entries.forEach { anim ->
                        val selected = anim == animationType
                        Surface(
                            onClick = { animationType = anim },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.testTag("editor_anim_${anim.name.lowercase()}")
                        ) {
                            Text(
                                text = anim.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bottom save actions
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 10.dp,
                        bottom = contentPadding.calculateBottomPadding() + 12.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSaveTheme(draftTheme, false)
                        onBack()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("editor_save_button")
                ) {
                    Text("Save Only")
                }
                Button(
                    onClick = {
                        onSaveTheme(draftTheme, true)
                        onBack()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("editor_save_apply_button")
                ) {
                    Text("Save & Apply")
                }
            }
        }
    }
}

@Composable
private fun ColorRow(
    label: String,
    choices: List<Color>,
    selected: Color,
    onSelect: (Color) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEach { color ->
                val isSelected = color == selected
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onSelect(color) }
                )
            }
        }
    }
}

@Composable
private fun SliderControl(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.titleMedium)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

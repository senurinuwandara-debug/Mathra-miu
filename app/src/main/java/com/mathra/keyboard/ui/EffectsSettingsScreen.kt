package com.mathra.keyboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.mathra.keyboard.AnimatedTeddyMascot
import com.mathra.keyboard.EffectsSettings
import com.mathra.keyboard.KeyPressEffectStyle
import com.mathra.keyboard.KeyboardAnimationLayer
import com.mathra.keyboard.KeyboardHapticsEngine
import com.mathra.keyboard.KeyboardSoundStyle
import com.mathra.keyboard.KeyboardThemePalette
import com.mathra.keyboard.RgbPreset
import com.mathra.keyboard.TeddyCharacter
import com.mathra.keyboard.ThemeAnimationType
import com.mathra.keyboard.VibrationMode
import kotlin.math.roundToInt

/**
 * Dedicated Phase 05 Animation, Key Effects, Teddy Character, RGB Gaming,
 * Sound Effects, and Vibration Studio Settings screen.
 */
@Composable
fun EffectsSettingsScreen(
    effects: EffectsSettings,
    theme: KeyboardThemePalette,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleBatterySaver: (Boolean) -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onChangeIntensity: (Float) -> Unit,
    onChangeParticleCount: (Int) -> Unit,
    onSelectKeyEffect: (KeyPressEffectStyle) -> Unit,
    onSelectBgOverride: (ThemeAnimationType?) -> Unit,
    onSelectTeddyCharacter: (TeddyCharacter) -> Unit,
    onToggleTeddyBg: (Boolean) -> Unit,
    onSelectRgbPreset: (RgbPreset) -> Unit,
    onChangeRgbSpeed: (Float) -> Unit,
    onChangeRgbBrightness: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectSoundStyle: (KeyboardSoundStyle) -> Unit,
    onChangeSoundVolume: (Float) -> Unit,
    onPreviewSound: (KeyboardSoundStyle) -> Unit,
    onSelectVibrationMode: (VibrationMode) -> Unit,
    onChangeVibrationIntensity: (Float) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val view = LocalView.current
    var teddyPokeCount by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("effects_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Settings"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Effects & Animations",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Key effects, Teddy mascot, RGB gaming, sound & vibration",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live mini keyboard stage preview
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(theme.backgroundTop, theme.backgroundBottom)))
                        .clickable {
                            teddyPokeCount += 1
                            KeyboardHapticsEngine.performKeyHaptic(
                                view,
                                true,
                                effects.vibrationMode,
                                effects.vibrationIntensity
                            )
                            if (effects.soundEnabled) onPreviewSound(effects.soundStyle)
                        }
                        .testTag("effects_live_stage")
                ) {
                    KeyboardAnimationLayer(
                        theme = theme,
                        animationsEnabled = effects.animationsEnabled,
                        batterySaverMode = effects.batterySaverMode,
                        animationSpeed = effects.animationSpeed,
                        animationIntensity = effects.animationIntensity,
                        particleCount = effects.particleCount,
                        backgroundOverride = effects.backgroundOverride,
                        rgbPreset = effects.rgbPreset,
                        rgbSpeed = effects.rgbSpeed,
                        rgbBrightness = effects.rgbBrightness,
                        isKeyboardVisible = true,
                        teddyCharacter = effects.teddyCharacter,
                        teddyShowBackground = effects.teddyShowBackground,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Live Effects Preview",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = theme.keyText
                            )
                            Text(
                                text = "Tap stage to test Teddy, sound & haptic",
                                fontSize = 11.sp,
                                color = theme.keySubText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf("M", "A", "T", "H", "R", "A").forEach { letter ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(theme.keyBackground.copy(alpha = theme.keyAlpha))
                                    ) {
                                        Text(
                                            text = letter,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = theme.keyText
                                        )
                                    }
                                }
                            }
                        }

                        if (effects.teddyCharacter != TeddyCharacter.NONE) {
                            AnimatedTeddyMascot(
                                character = effects.teddyCharacter,
                                typingPulseCount = teddyPokeCount,
                                animationsEnabled = effects.animationsEnabled,
                                batterySaverMode = effects.batterySaverMode,
                                size = 58.dp
                            )
                        }
                    }
                }
            }

            // 1. Master Animation & Performance
            item {
                FxSectionHeader(Icons.Filled.AutoAwesome, "Performance & Master Controls")
                FxCard {
                    FxSwitchRow(
                        title = "Enable Animations",
                        subtitle = "Turn live effects, RGB & keypress bursts on or off",
                        checked = effects.animationsEnabled,
                        onCheckedChange = onToggleAnimations,
                        testTag = "fx_switch_animations"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    FxSwitchRow(
                        title = "Battery Saver Mode",
                        subtitle = "Stops background rendering & reduces CPU on low-end devices",
                        checked = effects.batterySaverMode,
                        onCheckedChange = onToggleBatterySaver,
                        testTag = "fx_switch_battery_saver"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    FxSliderRow(
                        label = "Animation Speed",
                        valueText = String.format("%.1fx", effects.animationSpeed),
                        value = effects.animationSpeed,
                        range = 0.4f..2.0f,
                        enabled = effects.activeAnimationsAllowed,
                        onValueChange = onChangeSpeed,
                        testTag = "fx_slider_speed"
                    )
                    FxSliderRow(
                        label = "Glow & Effect Intensity",
                        valueText = "${(effects.animationIntensity * 100).roundToInt()}%",
                        value = effects.animationIntensity,
                        range = 0.15f..1.0f,
                        enabled = effects.activeAnimationsAllowed,
                        onValueChange = onChangeIntensity,
                        testTag = "fx_slider_intensity"
                    )
                    FxSliderRow(
                        label = "Particle Count",
                        valueText = "${effects.particleCount}",
                        value = effects.particleCount.toFloat(),
                        range = 4f..32f,
                        enabled = effects.activeAnimationsAllowed,
                        onValueChange = { onChangeParticleCount(it.roundToInt()) },
                        testTag = "fx_slider_particles"
                    )
                }
            }

            // 2. Key Press Animations
            item {
                FxSectionHeader(Icons.Filled.TouchApp, "Key Press Animations")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyPressEffectStyle.entries.forEach { style ->
                        FxChip(
                            label = style.displayName,
                            selected = effects.keyEffectStyle == style,
                            onClick = { onSelectKeyEffect(style) },
                            testTag = "fx_key_${style.name.lowercase()}"
                        )
                    }
                }
            }

            // 3. Background Effect Override
            item {
                FxSectionHeader(Icons.Filled.AutoAwesome, "Live Background Effect")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FxChip(
                        label = "Follow Theme",
                        selected = effects.backgroundOverride == null,
                        onClick = { onSelectBgOverride(null) },
                        testTag = "fx_bg_follow_theme"
                    )
                    ThemeAnimationType.entries.forEach { type ->
                        FxChip(
                            label = type.displayName,
                            selected = effects.backgroundOverride == type,
                            onClick = { onSelectBgOverride(type) },
                            testTag = "fx_bg_${type.name.lowercase()}"
                        )
                    }
                }
            }

            // 4. Teddy Character System
            item {
                FxSectionHeader(Icons.Filled.Pets, "Teddy Character Mascot")
                FxCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TeddyCharacter.entries.forEach { character ->
                            val selected = effects.teddyCharacter == character
                            Surface(
                                onClick = {
                                    onSelectTeddyCharacter(character)
                                    teddyPokeCount += 1
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .width(86.dp)
                                    .testTag("fx_teddy_${character.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (character == TeddyCharacter.NONE) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Text("—", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    } else {
                                        AnimatedTeddyMascot(
                                            character = character,
                                            typingPulseCount = if (selected) teddyPokeCount else 0,
                                            animationsEnabled = effects.activeAnimationsAllowed,
                                            batterySaverMode = effects.batterySaverMode,
                                            size = 40.dp
                                        )
                                    }
                                    Text(
                                        text = character.displayName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    FxSwitchRow(
                        title = "Teddy Background Watermark",
                        subtitle = "Show subtle floating teddy silhouettes behind keys",
                        checked = effects.teddyShowBackground,
                        onCheckedChange = onToggleTeddyBg,
                        testTag = "fx_switch_teddy_bg"
                    )
                }
            }

            // 5. RGB Gaming Engine
            item {
                FxSectionHeader(Icons.Filled.SportsEsports, "RGB Gaming Engine")
                FxCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RgbPreset.entries.forEach { preset ->
                            FxChip(
                                label = preset.displayName,
                                selected = effects.rgbPreset == preset,
                                onClick = { onSelectRgbPreset(preset) },
                                testTag = "fx_rgb_${preset.name.lowercase()}"
                            )
                        }
                    }
                    FxSliderRow(
                        label = "RGB Flow Speed",
                        valueText = String.format("%.1fx", effects.rgbSpeed),
                        value = effects.rgbSpeed,
                        range = 0.4f..2.5f,
                        enabled = effects.activeAnimationsAllowed && effects.rgbPreset != RgbPreset.OFF,
                        onValueChange = onChangeRgbSpeed,
                        testTag = "fx_slider_rgb_speed"
                    )
                    FxSliderRow(
                        label = "RGB Brightness",
                        valueText = "${(effects.rgbBrightness * 100).roundToInt()}%",
                        value = effects.rgbBrightness,
                        range = 0.2f..1.0f,
                        enabled = effects.activeAnimationsAllowed && effects.rgbPreset != RgbPreset.OFF,
                        onValueChange = onChangeRgbBrightness,
                        testTag = "fx_slider_rgb_brightness"
                    )
                }
            }

            // 6. Sound Effects
            item {
                FxSectionHeader(Icons.Filled.GraphicEq, "Keyboard Sound Effects")
                FxCard {
                    FxSwitchRow(
                        title = "Enable Key Sounds",
                        subtitle = "Original synthesized tones (zero audio files or permissions)",
                        checked = effects.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "fx_switch_sound"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeyboardSoundStyle.entries.forEach { style ->
                            FxChip(
                                label = style.displayName,
                                selected = effects.soundStyle == style,
                                onClick = {
                                    onSelectSoundStyle(style)
                                    if (style != KeyboardSoundStyle.NONE) onPreviewSound(style)
                                },
                                testTag = "fx_sound_${style.name.lowercase()}"
                            )
                        }
                    }
                    FxSliderRow(
                        label = "Sound Volume",
                        valueText = "${(effects.soundVolume * 100).roundToInt()}%",
                        value = effects.soundVolume,
                        range = 0f..1f,
                        enabled = effects.soundEnabled && effects.soundStyle != KeyboardSoundStyle.NONE,
                        onValueChange = onChangeSoundVolume,
                        testTag = "fx_slider_sound_vol"
                    )
                }
            }

            // 7. Vibration System
            item {
                FxSectionHeader(Icons.Filled.Vibration, "Vibration & Haptic Feedback")
                FxCard {
                    Spacer(modifier = Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val modes = VibrationMode.entries
                        modes.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = effects.vibrationMode == mode,
                                onClick = {
                                    onSelectVibrationMode(mode)
                                    KeyboardHapticsEngine.performKeyHaptic(
                                        view,
                                        true,
                                        mode,
                                        effects.vibrationIntensity
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                                modifier = Modifier.testTag("fx_vib_${mode.name.lowercase()}")
                            ) {
                                Text(mode.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FxSliderRow(
                        label = "Custom Vibration Intensity",
                        valueText = "${(effects.vibrationIntensity * 100).roundToInt()}%",
                        value = effects.vibrationIntensity,
                        range = 0.1f..1.0f,
                        enabled = effects.vibrationMode == VibrationMode.CUSTOM,
                        onValueChange = onChangeVibrationIntensity,
                        testTag = "fx_slider_vib_intensity"
                    )
                    OutlinedButton(
                        onClick = {
                            KeyboardHapticsEngine.performKeyHaptic(
                                view,
                                true,
                                effects.vibrationMode,
                                effects.vibrationIntensity
                            )
                        },
                        enabled = effects.vibrationMode != VibrationMode.OFF,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(bottom = 4.dp)
                            .testTag("fx_test_vibration_button")
                    ) {
                        Text("Test Vibration Feel")
                    }
                }
            }
        }
    }
}

@Composable
private fun FxSectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun FxCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            content()
        }
    }
}

@Composable
private fun FxSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun FxSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun FxChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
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
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PlusJakartaSansFontFamily,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

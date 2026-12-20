package com.mathra.keyboard

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ParticleSpec(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speedFactor: Float,
    val driftPhase: Float
)

/**
 * High-performance Canvas background animation & RGB Gaming Border engine.
 * - Renders 12 background effects (hearts, teddy float, sparkles, glowing keys,
 *   RGB lighting, bubbles, falling stars, animated gradient, moving clouds,
 *   glowing particles, galaxy, snowfall).
 * - Renders flowing 4-edge RGB borders & gradient glow for 5 gaming presets.
 * - Immediately stops running when hidden, disabled, or in battery-saver mode.
 */
@Composable
fun KeyboardAnimationLayer(
    theme: KeyboardThemePalette,
    animationsEnabled: Boolean,
    batterySaverMode: Boolean,
    animationSpeed: Float,
    animationIntensity: Float,
    particleCount: Int = 14,
    backgroundOverride: ThemeAnimationType? = null,
    rgbPreset: RgbPreset = RgbPreset.OFF,
    rgbSpeed: Float = 1.0f,
    rgbBrightness: Float = 0.75f,
    isKeyboardVisible: Boolean = true,
    teddyCharacter: TeddyCharacter = TeddyCharacter.NONE,
    teddyShowBackground: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeType = backgroundOverride ?: theme.animationType
    val showRgb = rgbPreset != RgbPreset.OFF
    val showTeddyBg = teddyShowBackground && teddyCharacter != TeddyCharacter.NONE

    if (!animationsEnabled || batterySaverMode || !isKeyboardVisible ||
        (activeType == ThemeAnimationType.NONE && !showRgb && !showTeddyBg)
    ) {
        return
    }

    val safeSpeed = animationSpeed.coerceIn(0.4f, 2.0f)
    val safeIntensity = animationIntensity.coerceIn(0.15f, 1.0f)
    val safeCount = particleCount.coerceIn(4, 32)
    val safeRgbSpeed = rgbSpeed.coerceIn(0.4f, 2.5f)
    val safeRgbBrightness = rgbBrightness.coerceIn(0.2f, 1.0f)

    val cycleMs = (9000f / safeSpeed).toInt().coerceIn(2400, 22000)
    val rgbCycleMs = (5500f / safeRgbSpeed).toInt().coerceIn(1400, 14000)

    val transition = rememberInfiniteTransition(label = "mathra_fx_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_phase"
    )
    val rgbPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rgbCycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_phase"
    )

    val particles = remember(activeType, theme.id, safeCount) {
        val rng = Random(theme.id.hashCode() + activeType.ordinal * 31)
        val effectiveCount = when (activeType) {
            ThemeAnimationType.MOVING_CLOUDS -> (safeCount / 2).coerceIn(3, 8)
            ThemeAnimationType.FLOATING_HEARTS, ThemeAnimationType.TEDDY_FLOAT ->
                (safeCount * 0.7f).toInt().coerceIn(4, 16)
            ThemeAnimationType.GALAXY -> safeCount.coerceIn(10, 32)
            ThemeAnimationType.SNOWFALL, ThemeAnimationType.SPARKLES,
            ThemeAnimationType.FALLING_STARS, ThemeAnimationType.GLOWING_PARTICLES,
            ThemeAnimationType.BUBBLES -> safeCount
            else -> 0
        }
        List(effectiveCount) {
            ParticleSpec(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radius = 0.55f + rng.nextFloat() * 0.9f,
                speedFactor = 0.65f + rng.nextFloat() * 0.75f,
                driftPhase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val accent = theme.toolbarAccent

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Optional subtle teddy watermark in background (never blocks keys!)
        if (showTeddyBg) {
            val bob = sin(phase * 2f * PI.toFloat()) * 6f
            val bgTeddyColor = teddyBaseColor(teddyCharacter).copy(alpha = 0.14f * safeIntensity)
            drawTeddyBadge(
                center = Offset(w * 0.86f, h * 0.34f + bob),
                radius = minOf(w, h) * 0.14f,
                color = bgTeddyColor
            )
            drawTeddyBadge(
                center = Offset(w * 0.14f, h * 0.68f - bob * 0.7f),
                radius = minOf(w, h) * 0.09f,
                color = bgTeddyColor.copy(alpha = 0.10f * safeIntensity)
            )
        }

        when (activeType) {
            ThemeAnimationType.ANIMATED_GRADIENT -> {
                val shift = sin(phase * 2f * PI.toFloat()) * 0.5f + 0.5f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.18f * safeIntensity),
                            Color.Transparent,
                            theme.enterBackgroundBottom.copy(alpha = 0.24f * safeIntensity)
                        ),
                        start = Offset(w * shift, 0f),
                        end = Offset(w * (1f - shift), h)
                    ),
                    size = size
                )
            }

            ThemeAnimationType.RGB_LIGHTING -> {
                drawRgbOverlay(
                    w = w,
                    h = h,
                    phase = rgbPhase,
                    colors = rgbPaletteColors(RgbPreset.RAINBOW_WAVE, rgbPhase),
                    intensity = safeIntensity
                )
            }

            ThemeAnimationType.GLOWING_KEYS -> {
                val pulse = sin(phase * 2f * PI.toFloat()) * 0.5f + 0.5f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = (0.14f + 0.16f * pulse) * safeIntensity),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.55f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.5f, h * 0.55f)
                )
            }

            ThemeAnimationType.BUBBLES -> {
                particles.forEach { p ->
                    val progress = (p.yOffset + phase * p.speedFactor) % 1f
                    val y = h * (1.1f - progress * 1.25f)
                    val x = w * p.xFraction + sin(phase * 4f * PI.toFloat() + p.driftPhase) * 14f
                    val r = 10f * p.radius
                    drawCircle(
                        color = Color.White.copy(alpha = 0.24f * safeIntensity),
                        radius = r,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.16f * safeIntensity),
                        radius = r * 0.35f,
                        center = Offset(x - r * 0.28f, y - r * 0.28f)
                    )
                }
            }

            ThemeAnimationType.SPARKLES -> {
                particles.forEach { p ->
                    val twinkle = sin(phase * 6f * PI.toFloat() * p.speedFactor + p.driftPhase) * 0.5f + 0.5f
                    val x = w * p.xFraction
                    val y = h * p.yOffset
                    val r = (5f + 6f * twinkle) * p.radius
                    val c = if (theme.isDark) {
                        accent.copy(alpha = (0.16f + 0.56f * twinkle) * safeIntensity)
                    } else {
                        Color.White.copy(alpha = (0.2f + 0.55f * twinkle) * safeIntensity)
                    }
                    drawLine(c, Offset(x - r, y), Offset(x + r, y), strokeWidth = 2f)
                    drawLine(c, Offset(x, y - r), Offset(x, y + r), strokeWidth = 2f)
                }
            }

            ThemeAnimationType.FALLING_STARS -> {
                particles.forEach { p ->
                    val progress = (p.yOffset + phase * p.speedFactor) % 1f
                    val x = w * ((p.xFraction + progress * 0.35f) % 1f)
                    val y = h * progress
                    val tail = 24f * p.radius
                    drawLine(
                        color = accent.copy(alpha = 0.38f * safeIntensity),
                        start = Offset(x - tail, y - tail * 0.65f),
                        end = Offset(x, y),
                        strokeWidth = 2.2f
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.68f * safeIntensity),
                        radius = 2.8f * p.radius,
                        center = Offset(x, y)
                    )
                }
            }

            ThemeAnimationType.FLOATING_HEARTS -> {
                particles.forEach { p ->
                    val progress = (p.yOffset + phase * p.speedFactor) % 1f
                    val y = h * (1.1f - progress * 1.25f)
                    val x = w * p.xFraction + cos(phase * 2f * PI.toFloat() + p.driftPhase) * 16f
                    val r = 9f * p.radius
                    drawHeart(
                        center = Offset(x, y),
                        size = r,
                        color = accent.copy(alpha = (0.20f + 0.14f * (1f - progress)) * safeIntensity)
                    )
                }
            }

            ThemeAnimationType.TEDDY_FLOAT -> {
                particles.forEach { p ->
                    val progress = (p.yOffset + phase * p.speedFactor * 0.7f) % 1f
                    val y = h * (1.12f - progress * 1.28f)
                    val x = w * p.xFraction + sin(phase * 2f * PI.toFloat() + p.driftPhase) * 12f
                    drawTeddyBadge(
                        center = Offset(x, y),
                        radius = 10f * p.radius,
                        color = accent.copy(alpha = 0.18f * safeIntensity)
                    )
                }
            }

            ThemeAnimationType.MOVING_CLOUDS -> {
                val cloudColor = if (theme.isDark) {
                    Color.White.copy(alpha = 0.08f * safeIntensity)
                } else {
                    Color.White.copy(alpha = 0.34f * safeIntensity)
                }
                particles.forEach { p ->
                    val x = ((p.xFraction + phase * p.speedFactor * 0.5f) % 1.3f - 0.15f) * w
                    val y = h * (0.18f + p.yOffset * 0.65f)
                    val r = 24f * p.radius
                    drawCircle(cloudColor, radius = r, center = Offset(x, y))
                    drawCircle(cloudColor, radius = r * 0.78f, center = Offset(x - r * 0.72f, y + r * 0.18f))
                    drawCircle(cloudColor, radius = r * 0.72f, center = Offset(x + r * 0.74f, y + r * 0.2f))
                }
            }

            ThemeAnimationType.GLOWING_PARTICLES -> {
                particles.forEach { p ->
                    val pulse = sin(phase * 4f * PI.toFloat() * p.speedFactor + p.driftPhase) * 0.5f + 0.5f
                    val x = w * p.xFraction + sin(phase * 2f * PI.toFloat() + p.driftPhase) * 10f
                    val y = h * ((p.yOffset + phase * 0.22f * p.speedFactor) % 1f)
                    val r = 12f * p.radius * (0.65f + 0.45f * pulse)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.42f * safeIntensity * (0.4f + 0.6f * pulse)),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(x, y)
                    )
                }
            }

            ThemeAnimationType.GALAXY -> {
                val nebulaShift = sin(phase * 2f * PI.toFloat()) * 0.12f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF9E6BFF).copy(alpha = 0.22f * safeIntensity),
                            Color(0xFF3E68FF).copy(alpha = 0.10f * safeIntensity),
                            Color.Transparent
                        ),
                        center = Offset(w * (0.35f + nebulaShift), h * 0.42f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * (0.35f + nebulaShift), h * 0.42f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF6AC1).copy(alpha = 0.18f * safeIntensity),
                            Color.Transparent
                        ),
                        center = Offset(w * (0.72f - nebulaShift), h * 0.64f),
                        radius = w * 0.44f
                    ),
                    radius = w * 0.44f,
                    center = Offset(w * (0.72f - nebulaShift), h * 0.64f)
                )
                particles.forEach { p ->
                    val twinkle = sin(phase * 6f * PI.toFloat() * p.speedFactor + p.driftPhase) * 0.5f + 0.5f
                    drawCircle(
                        color = Color.White.copy(alpha = (0.25f + 0.6f * twinkle) * safeIntensity),
                        radius = (1.6f + 2.1f * twinkle) * p.radius,
                        center = Offset(w * p.xFraction, h * p.yOffset)
                    )
                }
            }

            ThemeAnimationType.SNOWFALL -> {
                particles.forEach { p ->
                    val progress = (p.yOffset + phase * p.speedFactor * 0.85f) % 1f
                    val y = h * (-0.08f + progress * 1.18f)
                    val x = w * p.xFraction + sin(phase * 4f * PI.toFloat() + p.driftPhase) * 16f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.58f * safeIntensity),
                        radius = 3.2f * p.radius,
                        center = Offset(x, y)
                    )
                }
            }

            ThemeAnimationType.NONE -> Unit
        }

        // Dedicated Phase 05 RGB Gaming Border & Flowing Wash
        if (showRgb) {
            drawRgbOverlay(
                w = w,
                h = h,
                phase = rgbPhase,
                colors = rgbPaletteColors(rgbPreset, rgbPhase),
                intensity = safeRgbBrightness
            )
        }
    }
}

fun rgbPaletteColors(preset: RgbPreset, phase: Float): List<Color> {
    val hue = phase * 360f
    return when (preset) {
        RgbPreset.OFF -> listOf(Color.Transparent, Color.Transparent)
        RgbPreset.RAINBOW_WAVE -> listOf(
            Color.hsv(hue % 360f, 0.9f, 1f),
            Color.hsv((hue + 90f) % 360f, 0.9f, 1f),
            Color.hsv((hue + 180f) % 360f, 0.9f, 1f),
            Color.hsv((hue + 270f) % 360f, 0.9f, 1f),
            Color.hsv(hue % 360f, 0.9f, 1f)
        )
        RgbPreset.NEON_CYBER -> listOf(
            Color(0xFF00F0FF),
            Color(0xFFB13CFF),
            Color(0xFFFF2EC4),
            Color(0xFF00F0FF)
        )
        RgbPreset.SUNSET_PULSE -> listOf(
            Color(0xFFFF4D6D),
            Color(0xFFFF9F1C),
            Color(0xFFFFD166),
            Color(0xFFFF4D6D)
        )
        RgbPreset.ICE_BREAKER -> listOf(
            Color(0xFF38BDF8),
            Color(0xFF818CF8),
            Color(0xFFE0F2FE),
            Color(0xFF38BDF8)
        )
        RgbPreset.EMERALD_GLOW -> listOf(
            Color(0xFF10B981),
            Color(0xFF34D399),
            Color(0xFF06B6D4),
            Color(0xFF10B981)
        )
    }
}

private fun DrawScope.drawRgbOverlay(
    w: Float,
    h: Float,
    phase: Float,
    colors: List<Color>,
    intensity: Float
) {
    val shift = sin(phase * 2f * PI.toFloat()) * 0.5f + 0.5f
    val borderBrush = Brush.linearGradient(
        colors = colors.map { it.copy(alpha = (0.72f * intensity).coerceIn(0f, 1f)) },
        start = Offset(w * shift * 0.4f, 0f),
        end = Offset(w * (1f - shift * 0.3f), h)
    )
    drawRect(
        brush = Brush.linearGradient(
            colors = colors.map { it.copy(alpha = 0.14f * intensity) },
            start = Offset(w * shift, 0f),
            end = Offset(w * (1f - shift), h)
        ),
        size = size
    )
    drawRoundRect(
        brush = borderBrush,
        topLeft = Offset(3f, 3f),
        size = Size(w - 6f, h - 6f),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 5f)
    )
}

internal fun DrawScope.drawHeart(
    center: Offset,
    size: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.75f)
        cubicTo(
            center.x - size * 1.4f, center.y - size * 0.15f,
            center.x - size * 0.75f, center.y - size * 1.05f,
            center.x, center.y - size * 0.35f
        )
        cubicTo(
            center.x + size * 0.75f, center.y - size * 1.05f,
            center.x + size * 1.4f, center.y - size * 0.15f,
            center.x, center.y + size * 0.75f
        )
        close()
    }
    drawPath(path = path, color = color)
}

internal fun DrawScope.drawTeddyBadge(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(color = color, radius = radius * 0.42f, center = Offset(center.x - radius * 0.72f, center.y - radius * 0.68f))
    drawCircle(color = color, radius = radius * 0.42f, center = Offset(center.x + radius * 0.72f, center.y - radius * 0.68f))
    drawCircle(color = color, radius = radius, center = center)
}

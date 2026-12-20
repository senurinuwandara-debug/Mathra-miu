package com.mathra.keyboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

internal fun teddyBaseColor(character: TeddyCharacter): Color = when (character) {
    TeddyCharacter.NONE -> Color.Transparent
    TeddyCharacter.HONEY_BEAR -> Color(0xFFD9955A)
    TeddyCharacter.PINK_PUFF -> Color(0xFFF39BB5)
    TeddyCharacter.BLUE_CLOUD -> Color(0xFF7FB9E8)
    TeddyCharacter.LAVENDER_SLEEPY -> Color(0xFFB59AE8)
    TeddyCharacter.CYBER_BEAR -> Color(0xFF282E42)
}

private fun teddyInnerEarColor(character: TeddyCharacter): Color = when (character) {
    TeddyCharacter.HONEY_BEAR -> Color(0xFFF7D6B5)
    TeddyCharacter.PINK_PUFF -> Color(0xFFFFD8E5)
    TeddyCharacter.BLUE_CLOUD -> Color(0xFFCDE9FF)
    TeddyCharacter.LAVENDER_SLEEPY -> Color(0xFFE7DAFF)
    TeddyCharacter.CYBER_BEAR -> Color(0xFF00E5FF)
    TeddyCharacter.NONE -> Color.Transparent
}

private fun teddyAccentColor(character: TeddyCharacter): Color = when (character) {
    TeddyCharacter.HONEY_BEAR -> Color(0xFFC45B4D)
    TeddyCharacter.PINK_PUFF -> Color(0xFFE84F84)
    TeddyCharacter.BLUE_CLOUD -> Color(0xFF3E84C9)
    TeddyCharacter.LAVENDER_SLEEPY -> Color(0xFFFFD166)
    TeddyCharacter.CYBER_BEAR -> Color(0xFFFF2EC4)
    TeddyCharacter.NONE -> Color.Transparent
}

/**
 * Original vector/Canvas cute cartoon teddy mascot.
 * - Gentle idle bob & blink animation (pauses when animations disabled, battery-saver on, or hidden).
 * - Happy bounce + cheek glow wiggle reacting live to typingPulseCount!
 * - Zero bitmap overhead, crisp at any density, never overlaps keyboard keys.
 */
@Composable
fun AnimatedTeddyMascot(
    character: TeddyCharacter,
    typingPulseCount: Int,
    animationsEnabled: Boolean,
    batterySaverMode: Boolean,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    if (character == TeddyCharacter.NONE) return

    val active = animationsEnabled && !batterySaverMode
    var reactBounce by remember { mutableStateOf(false) }

    LaunchedEffect(typingPulseCount) {
        if (typingPulseCount > 0 && active) {
            reactBounce = true
            delay(180L)
            reactBounce = false
        }
    }

    val idleTransition = if (active) rememberInfiniteTransition(label = "teddy_idle") else null
    val idleBob by (idleTransition?.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    ) ?: remember { mutableStateOf(0f) })

    val blinkPhase by (idleTransition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    ) ?: remember { mutableStateOf(0f) })

    val bounceScale by animateFloatAsState(
        targetValue = if (reactBounce) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "react_scale"
    )
    val tiltDeg by animateFloatAsState(
        targetValue = if (reactBounce) (if (typingPulseCount % 2 == 0) 9f else -9f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "react_tilt"
    )

    val fur = teddyBaseColor(character)
    val innerEar = teddyInnerEarColor(character)
    val accent = teddyAccentColor(character)
    val isBlinking = active && blinkPhase > 0.94f

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = idleBob + if (reactBounce) -3f else 0f
                scaleX = bounceScale
                scaleY = bounceScale
                rotationZ = tiltDeg
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.56f
        val r = minOf(w, h) * 0.36f

        // Rounded ears
        val earR = r * 0.42f
        val leftEar = Offset(cx - r * 0.72f, cy - r * 0.72f)
        val rightEar = Offset(cx + r * 0.72f, cy - r * 0.72f)
        drawCircle(fur, radius = earR, center = leftEar)
        drawCircle(fur, radius = earR, center = rightEar)
        drawCircle(innerEar, radius = earR * 0.56f, center = leftEar)
        drawCircle(innerEar, radius = earR * 0.56f, center = rightEar)

        // Head
        drawCircle(fur, radius = r, center = Offset(cx, cy))

        // Cute accessory by character
        if (character == TeddyCharacter.PINK_PUFF) {
            drawCircle(accent, radius = r * 0.22f, center = Offset(cx - r * 0.28f, cy - r * 0.88f))
            drawCircle(accent, radius = r * 0.22f, center = Offset(cx + r * 0.08f, cy - r * 0.88f))
            drawCircle(Color.White, radius = r * 0.11f, center = Offset(cx - r * 0.1f, cy - r * 0.88f))
        } else if (character == TeddyCharacter.LAVENDER_SLEEPY) {
            drawCircle(accent, radius = r * 0.16f, center = Offset(cx + r * 0.78f, cy - r * 0.92f))
        }

        // Cream snout
        drawOval(
            color = if (character == TeddyCharacter.CYBER_BEAR) Color(0xFF3E4764) else Color(0xFFFFF5EA),
            topLeft = Offset(cx - r * 0.42f, cy - r * 0.05f),
            size = Size(r * 0.84f, r * 0.58f)
        )

        // Blush cheeks (brighter when reacting to typing!)
        val cheekAlpha = if (reactBounce) 0.72f else 0.40f
        drawCircle(
            color = accent.copy(alpha = cheekAlpha),
            radius = r * 0.18f,
            center = Offset(cx - r * 0.56f, cy + r * 0.14f)
        )
        drawCircle(
            color = accent.copy(alpha = cheekAlpha),
            radius = r * 0.18f,
            center = Offset(cx + r * 0.56f, cy + r * 0.14f)
        )

        // Eyes or cyber visor
        if (character == TeddyCharacter.CYBER_BEAR) {
            drawRoundRect(
                color = innerEar,
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.36f),
                size = Size(r * 1.24f, r * 0.28f),
                cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
            )
        } else if (isBlinking || reactBounce) {
            drawLine(
                color = Color(0xFF2B1C14),
                start = Offset(cx - r * 0.46f, cy - r * 0.20f),
                end = Offset(cx - r * 0.20f, cy - r * 0.20f),
                strokeWidth = r * 0.11f
            )
            drawLine(
                color = Color(0xFF2B1C14),
                start = Offset(cx + r * 0.20f, cy - r * 0.20f),
                end = Offset(cx + r * 0.46f, cy - r * 0.20f),
                strokeWidth = r * 0.11f
            )
        } else {
            drawCircle(Color(0xFF2B1C14), radius = r * 0.12f, center = Offset(cx - r * 0.33f, cy - r * 0.20f))
            drawCircle(Color(0xFF2B1C14), radius = r * 0.12f, center = Offset(cx + r * 0.33f, cy - r * 0.20f))
            drawCircle(Color.White, radius = r * 0.045f, center = Offset(cx - r * 0.36f, cy - r * 0.24f))
            drawCircle(Color.White, radius = r * 0.045f, center = Offset(cx + r * 0.30f, cy - r * 0.24f))
        }

        // Nose
        drawOval(
            color = if (character == TeddyCharacter.CYBER_BEAR) accent else Color(0xFF4A2E20),
            topLeft = Offset(cx - r * 0.14f, cy + r * 0.02f),
            size = Size(r * 0.28f, r * 0.19f)
        )

        // Small happy reaction heart dot above bear when typing
        if (reactBounce) {
            drawHeart(
                center = Offset(cx + r * 0.85f, cy - r * 0.6f),
                size = r * 0.24f,
                color = accent
            )
        }
    }
}

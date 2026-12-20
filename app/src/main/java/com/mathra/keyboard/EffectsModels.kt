package com.mathra.keyboard

enum class KeyPressEffectStyle(val displayName: String) {
    SOFT_BOUNCE("Soft Bounce"),
    RIPPLE("Ripple"),
    GLOW("Neon Glow"),
    COLOR_TRANSITION("Color Shift"),
    BUBBLE_POP("Bubble Pop"),
    HEART_POP("Heart Pop"),
    SPARKLE_BURST("Sparkles"),
    PRESS_3D("3D Press"),
    NONE("Classic")
}

enum class TeddyCharacter(val displayName: String, val subtitle: String) {
    NONE("None", "Minimal toolbar"),
    HONEY_BEAR("Honey", "Warm caramel bear"),
    PINK_PUFF("Berry", "Blush bear with bow"),
    BLUE_CLOUD("Cloud", "Sky blue bear"),
    LAVENDER_SLEEPY("Luna", "Starry lavender bear"),
    CYBER_BEAR("Neon", "Gamer visor bear")
}

enum class RgbPreset(val displayName: String) {
    OFF("Off"),
    RAINBOW_WAVE("Rainbow"),
    NEON_CYBER("Cyber"),
    SUNSET_PULSE("Sunset"),
    ICE_BREAKER("Ice Glow"),
    EMERALD_GLOW("Emerald")
}

enum class KeyboardSoundStyle(val displayName: String) {
    NONE("Muted"),
    SOFT_CLICK("Soft Click"),
    BUBBLE_POP("Bubble Pop"),
    TEDDY_POP("Teddy Pop"),
    MECHANICAL("Mechanical"),
    SOFT_TAP("Soft Tap"),
    CUSTOM_CHIME("Soft Chime")
}

enum class VibrationMode(val displayName: String) {
    OFF("Off"),
    LIGHT("Light"),
    MEDIUM("Medium"),
    CUSTOM("Custom")
}

/**
 * Full Phase 05 effects, animation, RGB gaming, teddy character, sound, and haptic settings.
 * Stored strictly locally via Jetpack DataStore.
 */
data class EffectsSettings(
    val animationsEnabled: Boolean = true,
    val batterySaverMode: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val animationIntensity: Float = 0.7f,
    val particleCount: Int = 14,
    val keyEffectStyle: KeyPressEffectStyle = KeyPressEffectStyle.SOFT_BOUNCE,
    val backgroundOverride: ThemeAnimationType? = null,
    val teddyCharacter: TeddyCharacter = TeddyCharacter.HONEY_BEAR,
    val teddyShowBackground: Boolean = false,
    val rgbPreset: RgbPreset = RgbPreset.OFF,
    val rgbSpeed: Float = 1.0f,
    val rgbBrightness: Float = 0.75f,
    val soundEnabled: Boolean = false,
    val soundStyle: KeyboardSoundStyle = KeyboardSoundStyle.SOFT_CLICK,
    val soundVolume: Float = 0.55f,
    val vibrationMode: VibrationMode = VibrationMode.LIGHT,
    val vibrationIntensity: Float = 0.5f,
    val isLoaded: Boolean = false
) {
    val activeAnimationsAllowed: Boolean
        get() = animationsEnabled && !batterySaverMode
}

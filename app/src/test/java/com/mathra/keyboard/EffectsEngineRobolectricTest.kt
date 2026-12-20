package com.mathra.keyboard

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EffectsEngineRobolectricTest {

    @Test
    fun `phase 05 exposes all key effects backgrounds teddy characters rgb presets and sounds`() {
        assertEquals(9, KeyPressEffectStyle.entries.size)
        assertEquals(6, TeddyCharacter.entries.size) // NONE + 5 original bears
        assertEquals(6, RgbPreset.entries.size) // OFF + 5 gaming presets
        assertEquals(7, KeyboardSoundStyle.entries.size) // NONE + 6 original sounds
        assertEquals(4, VibrationMode.entries.size)

        val bgTypes = ThemeAnimationType.entries.toSet()
        assertTrue(ThemeAnimationType.FLOATING_HEARTS in bgTypes)
        assertTrue(ThemeAnimationType.FALLING_STARS in bgTypes)
        assertTrue(ThemeAnimationType.MOVING_CLOUDS in bgTypes)
        assertTrue(ThemeAnimationType.BUBBLES in bgTypes)
        assertTrue(ThemeAnimationType.TEDDY_FLOAT in bgTypes)
        assertTrue(ThemeAnimationType.GLOWING_PARTICLES in bgTypes)
        assertTrue(ThemeAnimationType.ANIMATED_GRADIENT in bgTypes)
        assertTrue(ThemeAnimationType.RGB_LIGHTING in bgTypes)
        assertTrue(ThemeAnimationType.GALAXY in bgTypes)
        assertTrue(ThemeAnimationType.SNOWFALL in bgTypes)
    }

    @Test
    fun `rgb gaming engine produces flowing color palettes for every preset`() {
        RgbPreset.entries.forEach { preset ->
            val colors = rgbPaletteColors(preset, 0.35f)
            assertTrue("Preset $preset must return >= 2 colors", colors.size >= 2)
        }
        val wave0 = rgbPaletteColors(RgbPreset.RAINBOW_WAVE, 0f).first()
        val waveHalf = rgbPaletteColors(RgbPreset.RAINBOW_WAVE, 0.5f).first()
        assertTrue("Rainbow wave must animate over phase", wave0 != waveHalf)
    }

    @Test
    fun `synthesized sound engine generates real PCM waveforms and releases cleanly`() {
        val engine = KeyboardSoundEngine()
        assertEquals(0, engine.synthesizeWaveform(KeyboardSoundStyle.NONE).size)

        listOf(
            KeyboardSoundStyle.SOFT_CLICK,
            KeyboardSoundStyle.BUBBLE_POP,
            KeyboardSoundStyle.TEDDY_POP,
            KeyboardSoundStyle.MECHANICAL,
            KeyboardSoundStyle.SOFT_TAP,
            KeyboardSoundStyle.CUSTOM_CHIME
        ).forEach { style ->
            val pcm = engine.synthesizeWaveform(style)
            assertTrue("Sound $style must synthesize non-empty PCM", pcm.isNotEmpty())
            assertTrue("Sound $style must have non-zero amplitude", pcm.any { it.toInt() != 0 })
        }
        engine.release()
    }

    @Test
    fun `haptics engine maps all vibration modes and custom intensity safely`() {
        assertNull(KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.OFF, 0.5f))
        assertNotNull(KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.LIGHT, 0.5f))
        assertNotNull(KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.MEDIUM, 0.5f))
        val low = KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.CUSTOM, 0.15f)
        val mid = KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.CUSTOM, 0.5f)
        val high = KeyboardHapticsEngine.feedbackConstantFor(VibrationMode.CUSTOM, 0.95f)
        assertNotNull(low)
        assertNotNull(mid)
        assertNotNull(high)
    }

    @Test
    fun `datastore effects store persists all animation teddy rgb sound and vibration settings`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = EffectsStoreRepository.getInstance(context)

        repo.setAnimationsEnabled(true)
        repo.setBatterySaverMode(false)
        repo.setAnimationSpeed(1.6f)
        repo.setAnimationIntensity(0.85f)
        repo.setParticleCount(28)
        repo.setKeyEffectStyle(KeyPressEffectStyle.HEART_POP)
        repo.setBackgroundOverride(ThemeAnimationType.GALAXY)
        repo.setTeddyCharacter(TeddyCharacter.CYBER_BEAR)
        repo.setTeddyShowBackground(true)
        repo.setRgbPreset(RgbPreset.NEON_CYBER)
        repo.setRgbSpeed(1.8f)
        repo.setRgbBrightness(0.9f)
        repo.setSoundEnabled(true)
        repo.setSoundStyle(KeyboardSoundStyle.BUBBLE_POP)
        repo.setSoundVolume(0.7f)
        repo.setVibrationMode(VibrationMode.CUSTOM)
        repo.setVibrationIntensity(0.8f)

        val s = repo.state.value
        assertTrue(s.animationsEnabled)
        assertFalse(s.batterySaverMode)
        assertEquals(1.6f, s.animationSpeed, 0.01f)
        assertEquals(0.85f, s.animationIntensity, 0.01f)
        assertEquals(28, s.particleCount)
        assertEquals(KeyPressEffectStyle.HEART_POP, s.keyEffectStyle)
        assertEquals(ThemeAnimationType.GALAXY, s.backgroundOverride)
        assertEquals(TeddyCharacter.CYBER_BEAR, s.teddyCharacter)
        assertTrue(s.teddyShowBackground)
        assertEquals(RgbPreset.NEON_CYBER, s.rgbPreset)
        assertEquals(1.8f, s.rgbSpeed, 0.01f)
        assertEquals(0.9f, s.rgbBrightness, 0.01f)
        assertTrue(s.soundEnabled)
        assertEquals(KeyboardSoundStyle.BUBBLE_POP, s.soundStyle)
        assertEquals(0.7f, s.soundVolume, 0.01f)
        assertEquals(VibrationMode.CUSTOM, s.vibrationMode)
        assertEquals(0.8f, s.vibrationIntensity, 0.01f)

        // Bounds clamping check
        repo.setParticleCount(999)
        assertEquals(32, repo.state.value.particleCount)
        repo.setParticleCount(0)
        assertEquals(4, repo.state.value.particleCount)

        // Restore defaults cleanly
        repo.setParticleCount(14)
        repo.setBackgroundOverride(null)
        repo.setRgbPreset(RgbPreset.OFF)
        repo.setSoundEnabled(false)
        repo.setTeddyCharacter(TeddyCharacter.HONEY_BEAR)
        repo.setTeddyShowBackground(false)
        repo.setVibrationMode(VibrationMode.LIGHT)
    }

    @Test
    fun `phase 05 adds zero internet vibrate or broad storage permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val perms = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            ?.toSet()
            .orEmpty()
        assertFalse("android.permission.VIBRATE" in perms)
        assertFalse("android.permission.READ_MEDIA_IMAGES" in perms)
        assertFalse("android.permission.READ_EXTERNAL_STORAGE" in perms)
    }
}

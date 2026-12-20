package com.mathra.keyboard

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

private val Context.effectsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mathra_effects_store"
)

/**
 * Local Jetpack DataStore repository for Phase 05 animations, key effects,
 * teddy characters, RGB gaming controls, sound effects, and vibration settings.
 * Shared live between MainActivity and the real KeyboardService InputMethodService.
 */
class EffectsStoreRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.effectsDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(EffectsSettings())
    val state: StateFlow<EffectsSettings> = _state.asStateFlow()
    private val mutationVersion = AtomicLong(0L)

    init {
        scope.launch {
            dataStore.data.collectLatest { prefs ->
                val observed = mutationVersion.get()
                val decoded = decode(prefs)
                if (mutationVersion.get() == observed) {
                    _state.value = decoded
                }
            }
        }
    }

    private fun decode(prefs: Preferences): EffectsSettings {
        val keyEffect = enumOrDefault(prefs[KEY_PRESS_EFFECT], KeyPressEffectStyle.SOFT_BOUNCE)
        val bgRaw = prefs[KEY_BG_OVERRIDE]
        val bgOverride = bgRaw?.takeIf { it.isNotBlank() }?.let { name ->
            runCatching { ThemeAnimationType.valueOf(name) }.getOrNull()
        }
        val teddy = enumOrDefault(prefs[KEY_TEDDY_CHAR], TeddyCharacter.HONEY_BEAR)
        val rgb = enumOrDefault(prefs[KEY_RGB_PRESET], RgbPreset.OFF)
        val sound = enumOrDefault(prefs[KEY_SOUND_STYLE], KeyboardSoundStyle.SOFT_CLICK)
        val vib = enumOrDefault(prefs[KEY_VIBRATION_MODE], VibrationMode.LIGHT)

        return EffectsSettings(
            animationsEnabled = prefs[KEY_ANIM_ENABLED] ?: true,
            batterySaverMode = prefs[KEY_BATTERY_SAVER] ?: false,
            animationSpeed = (prefs[KEY_ANIM_SPEED] ?: 1.0f).coerceIn(0.4f, 2.0f),
            animationIntensity = (prefs[KEY_ANIM_INTENSITY] ?: 0.7f).coerceIn(0.15f, 1.0f),
            particleCount = (prefs[KEY_PARTICLE_COUNT] ?: 14).coerceIn(4, 32),
            keyEffectStyle = keyEffect,
            backgroundOverride = bgOverride,
            teddyCharacter = teddy,
            teddyShowBackground = prefs[KEY_TEDDY_BG] ?: false,
            rgbPreset = rgb,
            rgbSpeed = (prefs[KEY_RGB_SPEED] ?: 1.0f).coerceIn(0.4f, 2.5f),
            rgbBrightness = (prefs[KEY_RGB_BRIGHTNESS] ?: 0.75f).coerceIn(0.2f, 1.0f),
            soundEnabled = prefs[KEY_SOUND_ENABLED] ?: false,
            soundStyle = sound,
            soundVolume = (prefs[KEY_SOUND_VOLUME] ?: 0.55f).coerceIn(0f, 1f),
            vibrationMode = vib,
            vibrationIntensity = (prefs[KEY_VIBRATION_INTENSITY] ?: 0.5f).coerceIn(0.1f, 1f),
            isLoaded = true
        )
    }

    private suspend fun editAndSync(transform: (MutablePreferences) -> Unit) {
        val version = mutationVersion.incrementAndGet()
        val updated = dataStore.edit { transform(it) }
        if (mutationVersion.get() == version) {
            _state.value = decode(updated)
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    suspend fun update(
        transformState: (EffectsSettings) -> EffectsSettings,
        transformPrefs: (MutablePreferences) -> Unit
    ) {
        _state.value = transformState(_state.value)
        editAndSync(transformPrefs)
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) = update(
        { it.copy(animationsEnabled = enabled) },
        { it[KEY_ANIM_ENABLED] = enabled }
    )

    suspend fun setBatterySaverMode(enabled: Boolean) = update(
        { it.copy(batterySaverMode = enabled) },
        { it[KEY_BATTERY_SAVER] = enabled }
    )

    suspend fun setAnimationSpeed(speed: Float) {
        val v = speed.coerceIn(0.4f, 2.0f)
        update({ it.copy(animationSpeed = v) }, { it[KEY_ANIM_SPEED] = v })
    }

    suspend fun setAnimationIntensity(intensity: Float) {
        val v = intensity.coerceIn(0.15f, 1.0f)
        update({ it.copy(animationIntensity = v) }, { it[KEY_ANIM_INTENSITY] = v })
    }

    suspend fun setParticleCount(count: Int) {
        val v = count.coerceIn(4, 32)
        update({ it.copy(particleCount = v) }, { it[KEY_PARTICLE_COUNT] = v })
    }

    suspend fun setKeyEffectStyle(style: KeyPressEffectStyle) = update(
        { it.copy(keyEffectStyle = style) },
        { it[KEY_PRESS_EFFECT] = style.name }
    )

    suspend fun setBackgroundOverride(type: ThemeAnimationType?) = update(
        { it.copy(backgroundOverride = type) },
        { it[KEY_BG_OVERRIDE] = type?.name ?: "" }
    )

    suspend fun setTeddyCharacter(character: TeddyCharacter) = update(
        { it.copy(teddyCharacter = character) },
        { it[KEY_TEDDY_CHAR] = character.name }
    )

    suspend fun setTeddyShowBackground(show: Boolean) = update(
        { it.copy(teddyShowBackground = show) },
        { it[KEY_TEDDY_BG] = show }
    )

    suspend fun setRgbPreset(preset: RgbPreset) = update(
        { it.copy(rgbPreset = preset) },
        { it[KEY_RGB_PRESET] = preset.name }
    )

    suspend fun setRgbSpeed(speed: Float) {
        val v = speed.coerceIn(0.4f, 2.5f)
        update({ it.copy(rgbSpeed = v) }, { it[KEY_RGB_SPEED] = v })
    }

    suspend fun setRgbBrightness(brightness: Float) {
        val v = brightness.coerceIn(0.2f, 1.0f)
        update({ it.copy(rgbBrightness = v) }, { it[KEY_RGB_BRIGHTNESS] = v })
    }

    suspend fun setSoundEnabled(enabled: Boolean) = update(
        { it.copy(soundEnabled = enabled) },
        { it[KEY_SOUND_ENABLED] = enabled }
    )

    suspend fun setSoundStyle(style: KeyboardSoundStyle) = update(
        { it.copy(soundStyle = style) },
        { it[KEY_SOUND_STYLE] = style.name }
    )

    suspend fun setSoundVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        update({ it.copy(soundVolume = v) }, { it[KEY_SOUND_VOLUME] = v })
    }

    suspend fun setVibrationMode(mode: VibrationMode) = update(
        { it.copy(vibrationMode = mode) },
        { it[KEY_VIBRATION_MODE] = mode.name }
    )

    suspend fun setVibrationIntensity(intensity: Float) {
        val v = intensity.coerceIn(0.1f, 1f)
        update({ it.copy(vibrationIntensity = v) }, { it[KEY_VIBRATION_INTENSITY] = v })
    }

    companion object {
        private val KEY_ANIM_ENABLED = booleanPreferencesKey("fx_anim_enabled")
        private val KEY_BATTERY_SAVER = booleanPreferencesKey("fx_battery_saver")
        private val KEY_ANIM_SPEED = floatPreferencesKey("fx_anim_speed")
        private val KEY_ANIM_INTENSITY = floatPreferencesKey("fx_anim_intensity")
        private val KEY_PARTICLE_COUNT = intPreferencesKey("fx_particle_count")
        private val KEY_PRESS_EFFECT = stringPreferencesKey("fx_press_effect")
        private val KEY_BG_OVERRIDE = stringPreferencesKey("fx_bg_override")
        private val KEY_TEDDY_CHAR = stringPreferencesKey("fx_teddy_char")
        private val KEY_TEDDY_BG = booleanPreferencesKey("fx_teddy_bg")
        private val KEY_RGB_PRESET = stringPreferencesKey("fx_rgb_preset")
        private val KEY_RGB_SPEED = floatPreferencesKey("fx_rgb_speed")
        private val KEY_RGB_BRIGHTNESS = floatPreferencesKey("fx_rgb_brightness")
        private val KEY_SOUND_ENABLED = booleanPreferencesKey("fx_sound_enabled")
        private val KEY_SOUND_STYLE = stringPreferencesKey("fx_sound_style")
        private val KEY_SOUND_VOLUME = floatPreferencesKey("fx_sound_volume")
        private val KEY_VIBRATION_MODE = stringPreferencesKey("fx_vibration_mode")
        private val KEY_VIBRATION_INTENSITY = floatPreferencesKey("fx_vibration_intensity")

        @Volatile
        private var instance: EffectsStoreRepository? = null

        fun getInstance(context: Context): EffectsStoreRepository {
            return instance ?: synchronized(this) {
                instance ?: EffectsStoreRepository(context).also { instance = it }
            }
        }
    }
}

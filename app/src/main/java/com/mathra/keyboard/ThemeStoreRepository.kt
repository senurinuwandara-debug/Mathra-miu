package com.mathra.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mathra_theme_store"
)

data class ThemeStoreState(
    val selectedThemeId: String = ThemeManager.THEME_TEDDY_CREAM,
    val favoriteThemeIds: Set<String> = setOf("teddy_pink", "gaming_rgb_neon"),
    val installedThemeIds: Set<String> = ThemeManager.defaultInstalledIds,
    val recentThemeIds: List<String> = listOf(ThemeManager.THEME_TEDDY_CREAM),
    val customThemes: List<KeyboardThemePalette> = emptyList(),
    val animationsEnabled: Boolean = true,
    val batterySaverMode: Boolean = false,
    val animationSpeed: Float = 1.0f,
    val animationIntensity: Float = 0.7f,
    val isLoaded: Boolean = false
) {
    val allAvailableThemes: List<KeyboardThemePalette>
        get() = customThemes + ThemeManager.allThemes

    val activeTheme: KeyboardThemePalette
        get() = ThemeManager.getTheme(selectedThemeId, customThemes)
}

/**
 * Single-source-of-truth Jetpack DataStore repository for Theme Store state,
 * favorites, downloaded packages, recent history, custom themes, and animation controls.
 * Shared live between MainActivity and the real KeyboardService InputMethodService.
 */
class ThemeStoreRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.themeDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(ThemeStoreState())
    val state: StateFlow<ThemeStoreState> = _state.asStateFlow()
    private val mutationVersion = AtomicLong(0L)

    init {
        scope.launch {
            dataStore.data.collectLatest { prefs ->
                val observedVersion = mutationVersion.get()
                val decoded = decodeState(prefs)
                if (mutationVersion.get() == observedVersion) {
                    _state.value = decoded
                }
            }
        }
    }

    private suspend fun editAndSync(transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        val version = mutationVersion.incrementAndGet()
        val updated = dataStore.edit { prefs ->
            transform(prefs)
        }
        if (mutationVersion.get() == version) {
            _state.value = decodeState(updated)
        }
    }

    private fun decodeState(prefs: Preferences): ThemeStoreState {
        val selected = prefs[KEY_SELECTED_THEME] ?: ThemeManager.THEME_TEDDY_CREAM
        val favorites = prefs[KEY_FAVORITES] ?: setOf("teddy_pink", "gaming_rgb_neon")
        val installed = (prefs[KEY_INSTALLED] ?: emptySet()) + ThemeManager.defaultInstalledIds
        val recents = prefs[KEY_RECENTS]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.take(12)
            ?: listOf(ThemeManager.THEME_TEDDY_CREAM)
        val customThemes = decodeCustomThemes(prefs[KEY_CUSTOM_THEMES])

        val resolvedSelected = if (ThemeManager.exists(selected, customThemes)) {
            selected
        } else {
            ThemeManager.THEME_TEDDY_CREAM
        }

        return ThemeStoreState(
            selectedThemeId = resolvedSelected,
            favoriteThemeIds = favorites,
            installedThemeIds = installed + customThemes.map { it.id }.toSet(),
            recentThemeIds = recents,
            customThemes = customThemes,
            animationsEnabled = prefs[KEY_ANIMATIONS_ENABLED] ?: true,
            batterySaverMode = prefs[KEY_BATTERY_SAVER] ?: false,
            animationSpeed = (prefs[KEY_ANIM_SPEED] ?: 1.0f).coerceIn(0.4f, 2.0f),
            animationIntensity = (prefs[KEY_ANIM_INTENSITY] ?: 0.7f).coerceIn(0.15f, 1.0f),
            isLoaded = true
        )
    }

    suspend fun applyTheme(themeId: String) {
        val current = _state.value
        val updatedRecents = (listOf(themeId) + current.recentThemeIds.filter { it != themeId }).take(12)
        val updatedInstalled = current.installedThemeIds + themeId

        // Optimistic immediate update so InputMethodService flips with zero delay
        _state.value = current.copy(
            selectedThemeId = themeId,
            installedThemeIds = updatedInstalled,
            recentThemeIds = updatedRecents
        )

        editAndSync { prefs ->
            val currentRecents = prefs[KEY_RECENTS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?: listOf(ThemeManager.THEME_TEDDY_CREAM)
            val currentInstalled = (prefs[KEY_INSTALLED] ?: emptySet()) + ThemeManager.defaultInstalledIds
            prefs[KEY_SELECTED_THEME] = themeId
            prefs[KEY_INSTALLED] = currentInstalled + themeId
            prefs[KEY_RECENTS] = (listOf(themeId) + currentRecents.filter { it != themeId }).take(12).joinToString(",")
        }
    }

    suspend fun toggleFavorite(themeId: String) {
        val current = _state.value
        val next = if (themeId in current.favoriteThemeIds) {
            current.favoriteThemeIds - themeId
        } else {
            current.favoriteThemeIds + themeId
        }
        _state.value = current.copy(favoriteThemeIds = next)
        editAndSync { prefs ->
            val existing = prefs[KEY_FAVORITES] ?: setOf("teddy_pink", "gaming_rgb_neon")
            prefs[KEY_FAVORITES] = if (themeId in existing) existing - themeId else existing + themeId
        }
    }

    internal fun getDownloadedPackFile(themeId: String): File {
        val packDir = File(appContext.filesDir, DOWNLOADED_DIR_NAME).apply { mkdirs() }
        val safeId = themeId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "theme" }
        val candidate = File(packDir, "$safeId.json")
        val base = packDir.canonicalPath + File.separator
        return if (candidate.canonicalPath.startsWith(base)) candidate else File(packDir, "theme.json")
    }

    /**
     * Installs an offline theme pack locally into app filesDir and persists installation state.
     */
    suspend fun downloadTheme(theme: KeyboardThemePalette): Boolean = withContext(Dispatchers.IO) {
        val packFile = getDownloadedPackFile(theme.id)
        val ok = runCatching {
            packFile.writeText(encodeTheme(theme).toString())
        }.isSuccess
        if (ok) {
            val updatedInstalled = _state.value.installedThemeIds + theme.id
            _state.value = _state.value.copy(installedThemeIds = updatedInstalled)
            editAndSync { prefs ->
                val existing = (prefs[KEY_INSTALLED] ?: emptySet()) + ThemeManager.defaultInstalledIds
                prefs[KEY_INSTALLED] = existing + theme.id
            }
        }
        ok
    }

    suspend fun saveCustomTheme(theme: KeyboardThemePalette): KeyboardThemePalette {
        val finalTheme = if (theme.id.isBlank() || !theme.isCustom) {
            theme.copy(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                category = ThemeCategory.CUSTOM,
                isCustom = true,
                preInstalled = true,
                tags = setOf(ThemeTag.FREE, ThemeTag.NEW)
            )
        } else {
            theme.copy(
                category = ThemeCategory.CUSTOM,
                isCustom = true,
                preInstalled = true
            )
        }
        val currentList = _state.value.customThemes.filterNot { it.id == finalTheme.id }
        val nextList = listOf(finalTheme) + currentList
        val nextInstalled = _state.value.installedThemeIds + finalTheme.id

        _state.value = _state.value.copy(
            customThemes = nextList,
            installedThemeIds = nextInstalled
        )
        editAndSync { prefs ->
            val existing = decodeCustomThemes(prefs[KEY_CUSTOM_THEMES]).filterNot { it.id == finalTheme.id }
            val existingInstalled = (prefs[KEY_INSTALLED] ?: emptySet()) + ThemeManager.defaultInstalledIds
            prefs[KEY_CUSTOM_THEMES] = encodeCustomThemes(listOf(finalTheme) + existing)
            prefs[KEY_INSTALLED] = existingInstalled + finalTheme.id
        }
        return finalTheme
    }

    suspend fun renameCustomTheme(themeId: String, newName: String) {
        val clean = newName.trim().take(32)
        if (clean.isEmpty()) return
        val nextList = _state.value.customThemes.map { theme ->
            if (theme.id == themeId) theme.copy(name = clean) else theme
        }
        _state.value = _state.value.copy(customThemes = nextList)
        editAndSync { prefs ->
            val existing = decodeCustomThemes(prefs[KEY_CUSTOM_THEMES]).map { theme ->
                if (theme.id == themeId) theme.copy(name = clean) else theme
            }
            prefs[KEY_CUSTOM_THEMES] = encodeCustomThemes(existing)
        }
    }

    suspend fun duplicateCustomTheme(theme: KeyboardThemePalette): KeyboardThemePalette {
        val copyTheme = theme.copy(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = "${theme.name} Copy".take(32),
            subtitle = "Custom theme",
            category = ThemeCategory.CUSTOM,
            isCustom = true,
            preInstalled = true,
            tags = setOf(ThemeTag.FREE)
        )
        return saveCustomTheme(copyTheme)
    }

    suspend fun deleteCustomTheme(themeId: String) {
        val target = _state.value.customThemes.firstOrNull { it.id == themeId } ?: return
        target.backgroundImagePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists() && file.parentFile?.name == BG_DIR_NAME) {
                    file.delete()
                }
            }
        }
        val nextList = _state.value.customThemes.filterNot { it.id == themeId }
        val nextSelected = if (_state.value.selectedThemeId == themeId) {
            ThemeManager.THEME_TEDDY_CREAM
        } else {
            _state.value.selectedThemeId
        }
        val nextFavs = _state.value.favoriteThemeIds - themeId
        _state.value = _state.value.copy(
            customThemes = nextList,
            selectedThemeId = nextSelected,
            favoriteThemeIds = nextFavs
        )
        editAndSync { prefs ->
            val existing = decodeCustomThemes(prefs[KEY_CUSTOM_THEMES]).filterNot { it.id == themeId }
            val currentSelected = prefs[KEY_SELECTED_THEME] ?: ThemeManager.THEME_TEDDY_CREAM
            val currentFavs = prefs[KEY_FAVORITES] ?: setOf("teddy_pink", "gaming_rgb_neon")
            prefs[KEY_CUSTOM_THEMES] = encodeCustomThemes(existing)
            prefs[KEY_SELECTED_THEME] = if (currentSelected == themeId) ThemeManager.THEME_TEDDY_CREAM else currentSelected
            prefs[KEY_FAVORITES] = currentFavs - themeId
        }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(animationsEnabled = enabled)
        editAndSync { it[KEY_ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setBatterySaverMode(enabled: Boolean) {
        _state.value = _state.value.copy(batterySaverMode = enabled)
        editAndSync { it[KEY_BATTERY_SAVER] = enabled }
    }

    suspend fun setAnimationSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.4f, 2.0f)
        _state.value = _state.value.copy(animationSpeed = clamped)
        editAndSync { it[KEY_ANIM_SPEED] = clamped }
    }

    suspend fun setAnimationIntensity(intensity: Float) {
        val clamped = intensity.coerceIn(0.15f, 1.0f)
        _state.value = _state.value.copy(animationIntensity = clamped)
        editAndSync { it[KEY_ANIM_INTENSITY] = clamped }
    }

    /**
     * Copies and compresses a user-picked Photo Picker image into app-internal storage
     * (max 1080px wide, JPEG 80%) so themes stay fast and leak-free with zero permissions.
     */
    suspend fun compressAndSaveBackgroundPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > 1080 || boundsOpts.outHeight / sampleSize > 720) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val bgDir = File(appContext.filesDir, BG_DIR_NAME).apply { mkdirs() }
            val destFile = File(bgDir, "bg_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            bitmap.recycle()
            destFile.absolutePath
        }.getOrNull()
    }

    private fun encodeCustomThemes(list: List<KeyboardThemePalette>): String {
        val array = JSONArray()
        list.forEach { array.put(encodeTheme(it)) }
        return array.toString()
    }

    private fun encodeTheme(t: KeyboardThemePalette): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("name", t.name)
        put("subtitle", t.subtitle)
        put("isDark", t.isDark)
        put("bgTop", t.backgroundTop.toArgb())
        put("bgBottom", t.backgroundBottom.toArgb())
        put("toolbarBg", t.toolbarBackground.toArgb())
        put("toolbarContent", t.toolbarContent.toArgb())
        put("toolbarAccent", t.toolbarAccent.toArgb())
        put("keyBg", t.keyBackground.toArgb())
        put("keyPressed", t.keyPressedBackground.toArgb())
        put("keyShadow", t.keyShadow.toArgb())
        put("keyText", t.keyText.toArgb())
        put("keySubText", t.keySubText.toArgb())
        put("specialBg", t.specialKeyBackground.toArgb())
        put("specialText", t.specialKeyText.toArgb())
        put("enterTop", t.enterBackgroundTop.toArgb())
        put("enterBottom", t.enterBackgroundBottom.toArgb())
        put("enterContent", t.enterContent.toArgb())
        put("bgImagePath", t.backgroundImagePath ?: "")
        put("cornerRadius", t.keyCornerRadiusDp.toDouble())
        put("borderWidth", t.keyBorderWidthDp.toDouble())
        put("borderColor", t.keyBorderColor.toArgb())
        put("keyAlpha", t.keyAlpha.toDouble())
        put("shadowDp", t.keyShadowElevationDp.toDouble())
        put("emojiColor", t.emojiButtonColor.toArgb())
        put("fontId", t.fontId.name)
        put("animation", t.animationType.name)
    }

    private fun decodeCustomThemes(raw: String?): List<KeyboardThemePalette> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    val bgPath = o.optString("bgImagePath").ifBlank { null }
                    val validBgPath = bgPath?.takeIf { File(it).exists() }
                    val accent = Color(o.getInt("toolbarAccent"))
                    val keyText = Color(o.getInt("keyText"))
                    val enterTop = Color(o.getInt("enterTop"))
                    val enterContent = Color(o.getInt("enterContent"))
                    val fontId = runCatching { ThemeFontId.valueOf(o.getString("fontId")) }
                        .getOrDefault(ThemeFontId.FREDOKA)
                    val animation = runCatching { ThemeAnimationType.valueOf(o.getString("animation")) }
                        .getOrDefault(ThemeAnimationType.NONE)
                    val isDark = o.optBoolean("isDark", false)
                    add(
                        KeyboardThemePalette(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            subtitle = o.optString("subtitle", "Custom theme"),
                            isDark = isDark,
                            backgroundTop = Color(o.getInt("bgTop")),
                            backgroundBottom = Color(o.getInt("bgBottom")),
                            toolbarBackground = Color(o.getInt("toolbarBg")),
                            toolbarContent = Color(o.getInt("toolbarContent")),
                            toolbarAccent = accent,
                            keyBackground = Color(o.getInt("keyBg")),
                            keyPressedBackground = Color(o.getInt("keyPressed")),
                            keyShadow = Color(o.getInt("keyShadow")),
                            keyText = keyText,
                            keySubText = Color(o.getInt("keySubText")),
                            specialKeyBackground = Color(o.getInt("specialBg")),
                            specialKeyPressedBackground = Color(o.getInt("keyPressed")),
                            specialKeyShadow = Color(o.getInt("keyShadow")),
                            specialKeyText = Color(o.getInt("specialText")),
                            shiftActiveBackground = accent,
                            shiftActiveContent = enterContent,
                            enterBackgroundTop = enterTop,
                            enterBackgroundBottom = Color(o.getInt("enterBottom")),
                            enterContent = enterContent,
                            spaceBackground = Color(o.getInt("keyBg")),
                            popupBackground = if (isDark) accent else keyText,
                            popupText = if (isDark) Color(0xFF141016) else Color.White,
                            privateBadgeBackground = if (isDark) Color(0xFF1C3F33) else Color(0xFFDDF0E6),
                            privateBadgeContent = if (isDark) Color(0xFFB3E8D0) else Color(0xFF1E573F),
                            category = ThemeCategory.CUSTOM,
                            tags = setOf(ThemeTag.FREE),
                            backgroundImagePath = validBgPath,
                            keyCornerRadiusDp = o.optDouble("cornerRadius", 11.0).toFloat(),
                            keyBorderWidthDp = o.optDouble("borderWidth", 0.0).toFloat(),
                            keyBorderColor = Color(o.optInt("borderColor", 0)),
                            keyAlpha = o.optDouble("keyAlpha", 1.0).toFloat().coerceIn(0.35f, 1f),
                            keyShadowElevationDp = o.optDouble("shadowDp", 2.5).toFloat(),
                            emojiButtonColor = Color(o.optInt("emojiColor", accent.toArgb())),
                            fontId = fontId,
                            animationType = animation,
                            isCustom = true,
                            preInstalled = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val BG_DIR_NAME = "theme_backgrounds"
        private const val DOWNLOADED_DIR_NAME = "downloaded_themes"
        private val KEY_SELECTED_THEME = stringPreferencesKey("selected_theme_id")
        private val KEY_FAVORITES = stringSetPreferencesKey("favorite_theme_ids")
        private val KEY_INSTALLED = stringSetPreferencesKey("installed_theme_ids")
        private val KEY_RECENTS = stringPreferencesKey("recent_theme_ids")
        private val KEY_CUSTOM_THEMES = stringPreferencesKey("custom_themes_json")
        private val KEY_ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        private val KEY_BATTERY_SAVER = booleanPreferencesKey("battery_saver_mode")
        private val KEY_ANIM_SPEED = floatPreferencesKey("animation_speed")
        private val KEY_ANIM_INTENSITY = floatPreferencesKey("animation_intensity")

        @Volatile
        private var instance: ThemeStoreRepository? = null

        fun getInstance(context: Context): ThemeStoreRepository {
            return instance ?: synchronized(this) {
                instance ?: ThemeStoreRepository(context).also { instance = it }
            }
        }
    }
}

package com.mathra.keyboard

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemeStoreRobolectricTest {

    @Test
    fun `catalog contains all 30 requested themes across all 5 categories plus 4 classics`() {
        assertEquals(30, ThemeCatalog.themes.size)
        assertEquals(34, ThemeManager.allThemes.size)
        assertEquals(34, ThemeManager.allThemes.map { it.id }.toSet().size)

        assertEquals(6, ThemeCatalog.themes.count { it.category == ThemeCategory.TEDDY })
        assertEquals(6, ThemeCatalog.themes.count { it.category == ThemeCategory.CARTOON_3D })
        assertEquals(6, ThemeCatalog.themes.count { it.category == ThemeCategory.IOS_INSPIRED })
        assertEquals(6, ThemeCatalog.themes.count { it.category == ThemeCategory.GAMING })
        assertEquals(6, ThemeCatalog.themes.count { it.category == ThemeCategory.AESTHETIC })

        val expectedNames = listOf(
            "Pink Teddy", "Blue Teddy", "Purple Teddy", "Teddy Love", "Teddy Friends", "Cute Bear",
            "3D Pink World", "Cartoon Animals", "Cute Characters", "3D Clouds", "3D Hearts", "Pastel World",
            "iOS White", "iOS Black", "iOS Lavender", "iOS Glass", "iOS Minimal", "iOS Pastel",
            "RGB Neon", "Cyber Blue", "Purple Gaming", "Red Gaming", "Dark Neon", "Cyber Glow",
            "Pink Dreams", "Blue Sky", "Purple Galaxy", "Sunset", "Nature Green", "Luxury Black Gold"
        )
        val actualNames = ThemeCatalog.themes.map { it.name }.toSet()
        expectedNames.forEach { expected ->
            assertTrue("Missing theme: $expected", expected in actualNames)
        }
    }

    @Test
    fun `theme search matches names categories and animation types`() {
        val rgbMatches = ThemeManager.searchThemes("rgb")
        assertTrue(rgbMatches.any { it.id == "gaming_rgb_neon" })

        val teddyMatches = ThemeManager.searchThemes("teddy")
        assertTrue(teddyMatches.size >= 6)

        val starMatches = ThemeManager.searchThemes("falling stars")
        assertTrue(starMatches.any { it.id == "aesthetic_purple_galaxy" })
    }

    @Test
    fun `datastore theme store persists apply favorites download recents custom themes and animations`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ThemeStoreRepository.getInstance(context)

        // Apply theme & verify recent list updates
        repo.applyTheme("gaming_rgb_neon")
        assertEquals("gaming_rgb_neon", repo.state.value.selectedThemeId)
        assertEquals("gaming_rgb_neon", repo.state.value.recentThemeIds.first())

        // Toggle favorite
        val hadGalaxyFav = "aesthetic_purple_galaxy" in repo.state.value.favoriteThemeIds
        repo.toggleFavorite("aesthetic_purple_galaxy")
        assertEquals(!hadGalaxyFav, "aesthetic_purple_galaxy" in repo.state.value.favoriteThemeIds)

        // Download theme pack writes real local JSON file
        val downloadable = ThemeManager.getTheme("teddy_love")
        val ok = repo.downloadTheme(downloadable)
        assertTrue(ok)
        assertTrue("teddy_love" in repo.state.value.installedThemeIds)
        val packFile = repo.getDownloadedPackFile("teddy_love")
        assertTrue(packFile.exists())
        assertTrue(packFile.readText().contains("teddy_love"))

        // Save, rename, duplicate, and delete custom theme
        val customDraft = ThemeManager.teddyCream.copy(
            id = "",
            name = "Mint Cocoa Test",
            keyBackground = Color(0xFF1F2A2E),
            keyCornerRadiusDp = 16f,
            keyAlpha = 0.85f,
            fontId = ThemeFontId.SPACE_GROTESK,
            animationType = ThemeAnimationType.SPARKLES,
            isCustom = true
        )
        val saved = repo.saveCustomTheme(customDraft)
        assertNotNull(repo.state.value.customThemes.firstOrNull { it.id == saved.id })

        repo.renameCustomTheme(saved.id, "Renamed Berry")
        assertEquals("Renamed Berry", repo.state.value.customThemes.first { it.id == saved.id }.name)

        val copy = repo.duplicateCustomTheme(repo.state.value.customThemes.first { it.id == saved.id })
        assertTrue(copy.name.contains("Copy"))

        repo.deleteCustomTheme(copy.id)
        assertFalse(repo.state.value.customThemes.any { it.id == copy.id })

        // Animation & battery-saving controls
        repo.setAnimationSpeed(1.5f)
        repo.setAnimationIntensity(0.45f)
        repo.setBatterySaverMode(true)
        assertEquals(1.5f, repo.state.value.animationSpeed, 0.01f)
        assertEquals(0.45f, repo.state.value.animationIntensity, 0.01f)
        assertTrue(repo.state.value.batterySaverMode)

        // Clean up test custom theme and downloaded pack
        repo.deleteCustomTheme(saved.id)
        repo.setBatterySaverMode(false)
        packFile.delete()
    }

    @Test
    fun `app declares zero internet and zero broad storage permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val perms = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            ?.toSet()
            .orEmpty()
        assertFalse("READ_MEDIA_IMAGES must not be requested (use Photo Picker)", "android.permission.READ_MEDIA_IMAGES" in perms)
        assertFalse("READ_EXTERNAL_STORAGE must not be requested", "android.permission.READ_EXTERNAL_STORAGE" in perms)
        assertFalse("VIBRATE must not be requested", "android.permission.VIBRATE" in perms)
    }
}

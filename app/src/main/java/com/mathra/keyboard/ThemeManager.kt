package com.mathra.keyboard

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

enum class ThemeCategory(val displayName: String, val badgeEmoji: String) {
    TEDDY("Teddy", "🧸"),
    CARTOON_3D("3D Cartoon", "☁️"),
    IOS_INSPIRED("iOS Style", "◻️"),
    GAMING("Gaming RGB", "🎮"),
    AESTHETIC("Aesthetic", "✨"),
    CLASSIC("Classic", "🍯"),
    CUSTOM("My Themes", "🎨")
}

enum class ThemeTag(val displayName: String) {
    FEATURED("Featured"),
    TRENDING("Trending"),
    NEW("New"),
    POPULAR("Popular"),
    FREE("Free")
}

enum class ThemeAnimationType(val displayName: String) {
    NONE("None"),
    FLOATING_HEARTS("Floating Hearts"),
    TEDDY_FLOAT("Teddy Float"),
    SPARKLES("Sparkles"),
    GLOWING_KEYS("Glowing Keys"),
    RGB_LIGHTING("RGB Lighting"),
    BUBBLES("Bubbles"),
    FALLING_STARS("Falling Stars"),
    ANIMATED_GRADIENT("Animated Gradient"),
    MOVING_CLOUDS("Moving Clouds"),
    GLOWING_PARTICLES("Glowing Particles"),
    GALAXY("Galaxy"),
    SNOWFALL("Snowfall")
}

enum class ThemeFontId(val displayName: String) {
    FREDOKA("Fredoka"),
    JAKARTA("Jakarta"),
    NUNITO("Nunito"),
    SPACE_GROTESK("Space"),
    SYSTEM("System");

    fun toFontFamily(): FontFamily = when (this) {
        FREDOKA -> FredokaFontFamily
        JAKARTA -> PlusJakartaSansFontFamily
        NUNITO -> NunitoFontFamily
        SPACE_GROTESK -> SpaceGroteskFontFamily
        SYSTEM -> FontFamily.Default
    }
}

data class KeyboardThemePalette(
    val id: String,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val toolbarBackground: Color,
    val toolbarContent: Color,
    val toolbarAccent: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val keyShadow: Color,
    val keyText: Color,
    val keySubText: Color,
    val specialKeyBackground: Color,
    val specialKeyPressedBackground: Color,
    val specialKeyShadow: Color,
    val specialKeyText: Color,
    val shiftActiveBackground: Color,
    val shiftActiveContent: Color,
    val enterBackgroundTop: Color,
    val enterBackgroundBottom: Color,
    val enterContent: Color,
    val spaceBackground: Color,
    val popupBackground: Color,
    val popupText: Color,
    val privateBadgeBackground: Color,
    val privateBadgeContent: Color,
    // Phase 03 extended properties
    val category: ThemeCategory = ThemeCategory.CLASSIC,
    val tags: Set<ThemeTag> = setOf(ThemeTag.FREE),
    @DrawableRes val backgroundImageRes: Int? = null,
    val backgroundImagePath: String? = null,
    val keyCornerRadiusDp: Float = 11f,
    val keyBorderWidthDp: Float = 0f,
    val keyBorderColor: Color = Color.Transparent,
    val keyAlpha: Float = 1f,
    val keyShadowElevationDp: Float = 2.5f,
    val emojiButtonColor: Color = toolbarAccent,
    val fontId: ThemeFontId = ThemeFontId.FREDOKA,
    val animationType: ThemeAnimationType = ThemeAnimationType.NONE,
    val isCustom: Boolean = false,
    val preInstalled: Boolean = true
)

object ThemeManager {
    const val THEME_TEDDY_CREAM = "teddy_cream"
    const val THEME_HONEY_BERRY = "honey_berry"
    const val THEME_COCOA_NIGHT = "cocoa_night"
    const val THEME_MINT_BLOSSOM = "mint_blossom"

    val teddyCream = KeyboardThemePalette(
        id = THEME_TEDDY_CREAM,
        name = "Teddy Cream",
        subtitle = "Warm biscuit & caramel",
        isDark = false,
        backgroundTop = Color(0xFFF6E7D6),
        backgroundBottom = Color(0xFFEDD6BE),
        toolbarBackground = Color(0xFFFBF1E4),
        toolbarContent = Color(0xFF4F372B),
        toolbarAccent = Color(0xFFC86D3B),
        keyBackground = Color(0xFFFFFCF7),
        keyPressedBackground = Color(0xFFFCE8CE),
        keyShadow = Color(0xFFD5BBA0),
        keyText = Color(0xFF2E1E16),
        keySubText = Color(0xFF9C8170),
        specialKeyBackground = Color(0xFFE7CEB3),
        specialKeyPressedBackground = Color(0xFFD9B998),
        specialKeyShadow = Color(0xFFC6A685),
        specialKeyText = Color(0xFF3E291F),
        shiftActiveBackground = Color(0xFFF4B860),
        shiftActiveContent = Color(0xFF2E1E16),
        enterBackgroundTop = Color(0xFFD97B48),
        enterBackgroundBottom = Color(0xFFB85C2C),
        enterContent = Color.White,
        spaceBackground = Color(0xFFFFFCF7),
        popupBackground = Color(0xFF2E1E16),
        popupText = Color(0xFFFFF8F0),
        privateBadgeBackground = Color(0xFFDFF0E6),
        privateBadgeContent = Color(0xFF265942),
        category = ThemeCategory.CLASSIC,
        tags = setOf(ThemeTag.FEATURED, ThemeTag.POPULAR, ThemeTag.FREE),
        fontId = ThemeFontId.FREDOKA,
        animationType = ThemeAnimationType.TEDDY_FLOAT
    )

    val honeyBerry = KeyboardThemePalette(
        id = THEME_HONEY_BERRY,
        name = "Honey Berry",
        subtitle = "Blush peach & plum",
        isDark = false,
        backgroundTop = Color(0xFFFBE7E8),
        backgroundBottom = Color(0xFFF2D4DC),
        toolbarBackground = Color(0xFFFDF2F3),
        toolbarContent = Color(0xFF56323C),
        toolbarAccent = Color(0xFFC4556D),
        keyBackground = Color(0xFFFFFBFC),
        keyPressedBackground = Color(0xFFFCE0E6),
        keyShadow = Color(0xFFDCBAC3),
        keyText = Color(0xFF3A1D27),
        keySubText = Color(0xFF9E7481),
        specialKeyBackground = Color(0xFFEAC8D1),
        specialKeyPressedBackground = Color(0xFFDCB0BC),
        specialKeyShadow = Color(0xFFC899A7),
        specialKeyText = Color(0xFF4C2532),
        shiftActiveBackground = Color(0xFFF2A4A6),
        shiftActiveContent = Color(0xFF3A1D27),
        enterBackgroundTop = Color(0xFFD45F79),
        enterBackgroundBottom = Color(0xFFB0435C),
        enterContent = Color.White,
        spaceBackground = Color(0xFFFFFBFC),
        popupBackground = Color(0xFF3A1D27),
        popupText = Color(0xFFFFF5F7),
        privateBadgeBackground = Color(0xFFE2F1E9),
        privateBadgeContent = Color(0xFF265842),
        category = ThemeCategory.CLASSIC,
        tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
        fontId = ThemeFontId.NUNITO,
        animationType = ThemeAnimationType.FLOATING_HEARTS
    )

    val cocoaNight = KeyboardThemePalette(
        id = THEME_COCOA_NIGHT,
        name = "Cocoa Night",
        subtitle = "Espresso & amber honey",
        isDark = true,
        backgroundTop = Color(0xFF241A15),
        backgroundBottom = Color(0xFF18110E),
        toolbarBackground = Color(0xFF2C2019),
        toolbarContent = Color(0xFFEEDFD1),
        toolbarAccent = Color(0xFFF0AD58),
        keyBackground = Color(0xFF3A2B23),
        keyPressedBackground = Color(0xFF523E32),
        keyShadow = Color(0xFF1B120E),
        keyText = Color(0xFFFAF0E6),
        keySubText = Color(0xFFB0998A),
        specialKeyBackground = Color(0xFF2C201A),
        specialKeyPressedBackground = Color(0xFF3F2F27),
        specialKeyShadow = Color(0xFF150E0B),
        specialKeyText = Color(0xFFE8D5C4),
        shiftActiveBackground = Color(0xFFF0AD58),
        shiftActiveContent = Color(0xFF1D130D),
        enterBackgroundTop = Color(0xFFF2B665),
        enterBackgroundBottom = Color(0xFFD18E38),
        enterContent = Color(0xFF1E130D),
        spaceBackground = Color(0xFF3A2B23),
        popupBackground = Color(0xFFF5E6D6),
        popupText = Color(0xFF251811),
        privateBadgeBackground = Color(0xFF214034),
        privateBadgeContent = Color(0xFFB7E4CE),
        category = ThemeCategory.CLASSIC,
        tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
        fontId = ThemeFontId.JAKARTA,
        animationType = ThemeAnimationType.SPARKLES
    )

    val mintBlossom = KeyboardThemePalette(
        id = THEME_MINT_BLOSSOM,
        name = "Mint Blossom",
        subtitle = "Soft sage & milk white",
        isDark = false,
        backgroundTop = Color(0xFFE5F0EA),
        backgroundBottom = Color(0xFFD1E4DA),
        toolbarBackground = Color(0xFFF1F7F4),
        toolbarContent = Color(0xFF27453A),
        toolbarAccent = Color(0xFF47886D),
        keyBackground = Color(0xFFFCFEFD),
        keyPressedBackground = Color(0xFFD9EDE2),
        keyShadow = Color(0xFFB1CCC0),
        keyText = Color(0xFF1C352B),
        keySubText = Color(0xFF6B8E7F),
        specialKeyBackground = Color(0xFFC5DDD1),
        specialKeyPressedBackground = Color(0xFFB0CFC0),
        specialKeyShadow = Color(0xFF96B9A8),
        specialKeyText = Color(0xFF203D31),
        shiftActiveBackground = Color(0xFF83C2A4),
        shiftActiveContent = Color(0xFF11291F),
        enterBackgroundTop = Color(0xFF559B7D),
        enterBackgroundBottom = Color(0xFF3C7A5F),
        enterContent = Color.White,
        spaceBackground = Color(0xFFFCFEFD),
        popupBackground = Color(0xFF1C352B),
        popupText = Color(0xFFF2FAF6),
        privateBadgeBackground = Color(0xFFD3ECDE),
        privateBadgeContent = Color(0xFF1C4F3A),
        category = ThemeCategory.CLASSIC,
        tags = setOf(ThemeTag.FREE),
        fontId = ThemeFontId.NUNITO,
        animationType = ThemeAnimationType.BUBBLES
    )

    val allThemes: List<KeyboardThemePalette> by lazy {
        listOf(teddyCream, honeyBerry, cocoaNight, mintBlossom) + ThemeCatalog.themes
    }

    val defaultInstalledIds: Set<String> by lazy {
        allThemes.filter { it.preInstalled }.map { it.id }.toSet()
    }

    fun getTheme(
        id: String,
        customThemes: List<KeyboardThemePalette> = emptyList()
    ): KeyboardThemePalette {
        customThemes.firstOrNull { it.id == id }?.let { return it }
        return allThemes.firstOrNull { it.id == id } ?: teddyCream
    }

    fun exists(id: String, customThemes: List<KeyboardThemePalette> = emptyList()): Boolean =
        customThemes.any { it.id == id } || allThemes.any { it.id == id }

    fun searchThemes(
        query: String,
        source: List<KeyboardThemePalette> = allThemes
    ): List<KeyboardThemePalette> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return source
        return source.filter { theme ->
            theme.name.lowercase().contains(clean) ||
                theme.subtitle.lowercase().contains(clean) ||
                theme.category.displayName.lowercase().contains(clean) ||
                theme.animationType.displayName.lowercase().contains(clean)
        }
    }
}

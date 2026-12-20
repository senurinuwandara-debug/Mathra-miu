package com.mathra.keyboard

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Curated catalog of 30 original Mathra Keyboard themes across 5 collections:
 * Teddy Collection (6), 3D Cartoon (6), iOS Inspired (6), Gaming (6), and Aesthetic (6).
 */
object ThemeCatalog {

    private fun buildTheme(
        id: String,
        name: String,
        subtitle: String,
        category: ThemeCategory,
        isDark: Boolean,
        bgTop: Long,
        bgBottom: Long,
        keyBg: Long,
        specialBg: Long,
        keyText: Long,
        accent: Long,
        enterBottom: Long = accent,
        tags: Set<ThemeTag> = setOf(ThemeTag.FREE),
        @DrawableRes bgImageRes: Int? = null,
        cornerRadius: Float = 11f,
        borderWidth: Float = 0f,
        borderColor: Long = 0x00000000,
        keyAlpha: Float = 1f,
        shadowDp: Float = 2.5f,
        fontId: ThemeFontId = ThemeFontId.FREDOKA,
        animation: ThemeAnimationType = ThemeAnimationType.NONE,
        preInstalled: Boolean = false
    ): KeyboardThemePalette {
        val bgTopC = Color(bgTop)
        val bgBottomC = Color(bgBottom)
        val keyBgC = Color(keyBg)
        val specialBgC = Color(specialBg)
        val keyTextC = Color(keyText)
        val accentC = Color(accent)
        val enterBottomC = Color(enterBottom)

        val toolbarBg = if (isDark) bgTopC.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.85f)
        val keyPressed = if (isDark) accentC.copy(alpha = 0.34f) else accentC.copy(alpha = 0.22f)
        val keyShadow = if (isDark) Color(0xFF09090D) else specialBgC.copy(alpha = 0.72f)
        val subText = if (isDark) keyTextC.copy(alpha = 0.62f) else keyTextC.copy(alpha = 0.56f)
        val enterContent = if (isColorLight(accentC)) Color(0xFF1A1412) else Color.White

        return KeyboardThemePalette(
            id = id,
            name = name,
            subtitle = subtitle,
            isDark = isDark,
            backgroundTop = bgTopC,
            backgroundBottom = bgBottomC,
            toolbarBackground = toolbarBg,
            toolbarContent = keyTextC,
            toolbarAccent = accentC,
            keyBackground = keyBgC,
            keyPressedBackground = keyPressed,
            keyShadow = keyShadow,
            keyText = keyTextC,
            keySubText = subText,
            specialKeyBackground = specialBgC,
            specialKeyPressedBackground = keyPressed,
            specialKeyShadow = keyShadow,
            specialKeyText = keyTextC,
            shiftActiveBackground = accentC,
            shiftActiveContent = enterContent,
            enterBackgroundTop = accentC,
            enterBackgroundBottom = enterBottomC,
            enterContent = enterContent,
            spaceBackground = keyBgC,
            popupBackground = if (isDark) accentC else keyTextC,
            popupText = if (isDark) Color(0xFF141016) else Color.White,
            privateBadgeBackground = if (isDark) Color(0xFF1C3F33) else Color(0xFFDDF0E6),
            privateBadgeContent = if (isDark) Color(0xFFB3E8D0) else Color(0xFF1E573F),
            category = category,
            tags = tags,
            backgroundImageRes = bgImageRes,
            keyCornerRadiusDp = cornerRadius,
            keyBorderWidthDp = borderWidth,
            keyBorderColor = Color(borderColor),
            keyAlpha = keyAlpha,
            keyShadowElevationDp = shadowDp,
            emojiButtonColor = accentC,
            fontId = fontId,
            animationType = animation,
            preInstalled = preInstalled
        )
    }

    private fun isColorLight(color: Color): Boolean {
        val luminance = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
        return luminance > 0.62f
    }

    val themes: List<KeyboardThemePalette> = listOf(
        // ==================== TEDDY COLLECTION (6) ====================
        buildTheme(
            id = "teddy_pink",
            name = "Pink Teddy",
            subtitle = "Plush rose clouds & hearts",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFFFE4EC, bgBottom = 0xFFFAD0DF,
            keyBg = 0xFFFFF8FA, specialBg = 0xFFF6C2D4,
            keyText = 0xFF4A2233, accent = 0xFFE3648E, enterBottom = 0xFFC74672,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.TRENDING, ThemeTag.POPULAR, ThemeTag.FREE),
            bgImageRes = R.drawable.img_theme_teddy_bg_1797764103406,
            cornerRadius = 14f, keyAlpha = 0.9f, shadowDp = 3f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.FLOATING_HEARTS,
            preInstalled = true
        ),
        buildTheme(
            id = "teddy_blue",
            name = "Blue Teddy",
            subtitle = "Baby sky plush & bubbles",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFDFF0FF, bgBottom = 0xFFC2E1FC,
            keyBg = 0xFFF7FBFF, specialBg = 0xFFB8D9F8,
            keyText = 0xFF1D3652, accent = 0xFF4A90D9, enterBottom = 0xFF2E6EB5,
            tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 14f, shadowDp = 3f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.TEDDY_FLOAT,
            preInstalled = true
        ),
        buildTheme(
            id = "teddy_purple",
            name = "Purple Teddy",
            subtitle = "Lavender plush & sparkles",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFEDE4FF, bgBottom = 0xFFD9C8FA,
            keyBg = 0xFFFBF8FF, specialBg = 0xFFD0B9F6,
            keyText = 0xFF332052, accent = 0xFF8C62D6, enterBottom = 0xFF6B43B2,
            tags = setOf(ThemeTag.NEW, ThemeTag.FREE),
            cornerRadius = 14f, shadowDp = 3f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.SPARKLES,
            preInstalled = true
        ),
        buildTheme(
            id = "teddy_love",
            name = "Teddy Love",
            subtitle = "Warm blush & floating hearts",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFFFECEA, bgBottom = 0xFFFAC6C0,
            keyBg = 0xFFFFF8F7, specialBg = 0xFFF4B6AF,
            keyText = 0xFF521E1F, accent = 0xFFD94F5A, enterBottom = 0xFFB5333E,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.TRENDING, ThemeTag.FREE),
            bgImageRes = R.drawable.img_theme_teddy_bg_1797764103406,
            cornerRadius = 15f, keyAlpha = 0.88f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.FLOATING_HEARTS,
            preInstalled = false
        ),
        buildTheme(
            id = "teddy_friends",
            name = "Teddy Friends",
            subtitle = "Buttercream, peach & cocoa",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFFFF3DD, bgBottom = 0xFFF6D9B1,
            keyBg = 0xFFFFFCF6, specialBg = 0xFFEDCA9C,
            keyText = 0xFF432A16, accent = 0xFFD47B42, enterBottom = 0xFFB05C28,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 13f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.TEDDY_FLOAT,
            preInstalled = false
        ),
        buildTheme(
            id = "teddy_cute_bear",
            name = "Cute Bear",
            subtitle = "Soft mocha bear silhouette",
            category = ThemeCategory.TEDDY,
            isDark = false,
            bgTop = 0xFFF1E2D3, bgBottom = 0xFFDFC6AE,
            keyBg = 0xFFFDF8F2, specialBg = 0xFFD4B497,
            keyText = 0xFF332014, accent = 0xFFA4663F, enterBottom = 0xFF814B29,
            tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 16f, borderWidth = 1f, borderColor = 0x448A5A3A,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.TEDDY_FLOAT,
            preInstalled = true
        ),

        // ==================== 3D CARTOON (6) ====================
        buildTheme(
            id = "cartoon_3d_pink",
            name = "3D Pink World",
            subtitle = "Puffy candy clay keycaps",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFFFD8EA, bgBottom = 0xFFFFB5D5,
            keyBg = 0xFFFFF4F9, specialBg = 0xFFFAA2C9,
            keyText = 0xFF561D39, accent = 0xFFF04E93, enterBottom = 0xFFC93173,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.TRENDING, ThemeTag.FREE),
            cornerRadius = 16f, shadowDp = 4f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.BUBBLES,
            preInstalled = true
        ),
        buildTheme(
            id = "cartoon_animals",
            name = "Cartoon Animals",
            subtitle = "Sunny meadow & joyful pops",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFEAF7D8, bgBottom = 0xFFCDEBB0,
            keyBg = 0xFFFDFEF9, specialBg = 0xFFB8DE94,
            keyText = 0xFF254217, accent = 0xFF66A63A, enterBottom = 0xFF4B8423,
            tags = setOf(ThemeTag.NEW, ThemeTag.FREE),
            cornerRadius = 15f, shadowDp = 3.5f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.TEDDY_FLOAT,
            preInstalled = false
        ),
        buildTheme(
            id = "cartoon_cute_chars",
            name = "Cute Characters",
            subtitle = "Apricot toybox rounded keys",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFFFEED2, bgBottom = 0xFFFFD39C,
            keyBg = 0xFFFFFAF2, specialBg = 0xFFF7BE79,
            keyText = 0xFF4E2D0F, accent = 0xFFEB7D2E, enterBottom = 0xFFC96016,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 16f, shadowDp = 4f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.SPARKLES,
            preInstalled = false
        ),
        buildTheme(
            id = "cartoon_3d_clouds",
            name = "3D Clouds",
            subtitle = "Fluffy sky-pillow bubbles",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFE8F4FF, bgBottom = 0xFFC6E3FF,
            keyBg = 0xFFFFFFFF, specialBg = 0xFFC2DDF6,
            keyText = 0xFF1F3B57, accent = 0xFF4C9BE8, enterBottom = 0xFF2F7CC7,
            tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 18f, shadowDp = 3.5f, keyAlpha = 0.94f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.BUBBLES,
            preInstalled = true
        ),
        buildTheme(
            id = "cartoon_3d_hearts",
            name = "3D Hearts",
            subtitle = "Glossy coral heart glow",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFFFE3E8, bgBottom = 0xFFFFC1CE,
            keyBg = 0xFFFFF8F9, specialBg = 0xFFF7AAB9,
            keyText = 0xFF541C2B, accent = 0xFFE84C6E, enterBottom = 0xFFC22D4E,
            tags = setOf(ThemeTag.TRENDING, ThemeTag.FREE),
            cornerRadius = 16f, shadowDp = 4f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.FLOATING_HEARTS,
            preInstalled = false
        ),
        buildTheme(
            id = "cartoon_pastel_world",
            name = "Pastel World",
            subtitle = "Sorbet gradient rainbow",
            category = ThemeCategory.CARTOON_3D,
            isDark = false,
            bgTop = 0xFFF6E7FF, bgBottom = 0xFFD9F3F0,
            keyBg = 0xFFFFFEFF, specialBg = 0xFFD8E6F7,
            keyText = 0xFF2D2B42, accent = 0xFF9C72E8, enterBottom = 0xFF7B50CC,
            tags = setOf(ThemeTag.NEW, ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 15f, shadowDp = 3.5f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.ANIMATED_GRADIENT,
            preInstalled = true
        ),

        // ==================== iOS INSPIRED (6) ====================
        buildTheme(
            id = "ios_white",
            name = "iOS White",
            subtitle = "Clean pearl slate & blue",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = false,
            bgTop = 0xFFE5E7EC, bgBottom = 0xFFD5D8E0,
            keyBg = 0xFFFFFFFF, specialBg = 0xFFBCC3CE,
            keyText = 0xFF14171D, accent = 0xFF0A84FF, enterBottom = 0xFF006BE0,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 8f, shadowDp = 1.5f,
            fontId = ThemeFontId.SYSTEM, animation = ThemeAnimationType.NONE,
            preInstalled = true
        ),
        buildTheme(
            id = "ios_black",
            name = "iOS Black",
            subtitle = "True matte charcoal dark",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = true,
            bgTop = 0xFF1A1B1E, bgBottom = 0xFF111214,
            keyBg = 0xFF34363B, specialBg = 0xFF232529,
            keyText = 0xFFF5F6F8, accent = 0xFF0A84FF, enterBottom = 0xFF006BE0,
            tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 8f, shadowDp = 1f,
            fontId = ThemeFontId.SYSTEM, animation = ThemeAnimationType.NONE,
            preInstalled = true
        ),
        buildTheme(
            id = "ios_lavender",
            name = "iOS Lavender",
            subtitle = "Soft iris fog & crisp keys",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = false,
            bgTop = 0xFFECE9FA, bgBottom = 0xFFDCD6F5,
            keyBg = 0xFFFFFFFF, specialBg = 0xFFC6BCEB,
            keyText = 0xFF271F4A, accent = 0xFF6E56CF, enterBottom = 0xFF563FB3,
            tags = setOf(ThemeTag.NEW, ThemeTag.FREE),
            cornerRadius = 9f, shadowDp = 1.5f,
            fontId = ThemeFontId.JAKARTA, animation = ThemeAnimationType.NONE,
            preInstalled = false
        ),
        buildTheme(
            id = "ios_glass",
            name = "iOS Glass",
            subtitle = "Frosted translucent keycaps",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = false,
            bgTop = 0xFFDCE6F4, bgBottom = 0xFFC5D5EB,
            keyBg = 0xFFFFFFFF, specialBg = 0xFFC3D2E6,
            keyText = 0xFF162438, accent = 0xFF2F7CF6, enterBottom = 0xFF1B61D6,
            tags = setOf(ThemeTag.TRENDING, ThemeTag.FREE),
            cornerRadius = 10f, borderWidth = 1f, borderColor = 0x99FFFFFF,
            keyAlpha = 0.72f, shadowDp = 1f,
            fontId = ThemeFontId.JAKARTA, animation = ThemeAnimationType.ANIMATED_GRADIENT,
            preInstalled = true
        ),
        buildTheme(
            id = "ios_minimal",
            name = "iOS Minimal",
            subtitle = "Paper-flat studio minimalism",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = false,
            bgTop = 0xFFF2F1EE, bgBottom = 0xFFE9E7E2,
            keyBg = 0xFFFCFCFA, specialBg = 0xFFDDDAD3,
            keyText = 0xFF21211E, accent = 0xFF2E2E2B, enterBottom = 0xFF181816,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 7f, borderWidth = 0.75f, borderColor = 0x22000000,
            shadowDp = 0.5f,
            fontId = ThemeFontId.JAKARTA, animation = ThemeAnimationType.NONE,
            preInstalled = false
        ),
        buildTheme(
            id = "ios_pastel",
            name = "iOS Pastel",
            subtitle = "Warm shell & sky blue",
            category = ThemeCategory.IOS_INSPIRED,
            isDark = false,
            bgTop = 0xFFF7ECE6, bgBottom = 0xFFE8EEF5,
            keyBg = 0xFFFFFEFD, specialBg = 0xFFD7DEE8,
            keyText = 0xFF262D3A, accent = 0xFF5B8DEF, enterBottom = 0xFF3E6ED1,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 9f, shadowDp = 1.5f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.NONE,
            preInstalled = false
        ),

        // ==================== GAMING (6) ====================
        buildTheme(
            id = "gaming_rgb_neon",
            name = "RGB Neon",
            subtitle = "Live sweeping rainbow glow",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF0F101A, bgBottom = 0xFF08090F,
            keyBg = 0xFF1A1D2D, specialBg = 0xFF131522,
            keyText = 0xFFF2F7FF, accent = 0xFF00E5FF, enterBottom = 0xFFFF2EE6,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.TRENDING, ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 8f, borderWidth = 1.2f, borderColor = 0x6600E5FF,
            shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.RGB_LIGHTING,
            preInstalled = true
        ),
        buildTheme(
            id = "gaming_cyber_blue",
            name = "Cyber Blue",
            subtitle = "Electric cyan mech keys",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF0A1624, bgBottom = 0xFF050C16,
            keyBg = 0xFF13263B, specialBg = 0xFF0E1D2E,
            keyText = 0xFFD9F6FF, accent = 0xFF00D1FF, enterBottom = 0xFF008CFF,
            tags = setOf(ThemeTag.TRENDING, ThemeTag.FREE),
            cornerRadius = 7f, borderWidth = 1f, borderColor = 0x5500D1FF,
            shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.GLOWING_KEYS,
            preInstalled = true
        ),
        buildTheme(
            id = "gaming_purple",
            name = "Purple Gaming",
            subtitle = "Ultraviolet esports chassis",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF1A0F2E, bgBottom = 0xFF0E081B,
            keyBg = 0xFF281945, specialBg = 0xFF1D1234,
            keyText = 0xFFF3E8FF, accent = 0xFFB966FF, enterBottom = 0xFF7D2EFF,
            tags = setOf(ThemeTag.NEW, ThemeTag.FREE),
            cornerRadius = 8f, borderWidth = 1f, borderColor = 0x55C077FF,
            shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.GLOWING_KEYS,
            preInstalled = false
        ),
        buildTheme(
            id = "gaming_red",
            name = "Red Gaming",
            subtitle = "Crimson tactical backlight",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF1D0D0F, bgBottom = 0xFF110708,
            keyBg = 0xFF2D161A, specialBg = 0xFF211013,
            keyText = 0xFFFFECEF, accent = 0xFFFF3855, enterBottom = 0xFFC81D3A,
            tags = setOf(ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 7f, borderWidth = 1f, borderColor = 0x55FF3855,
            shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.GLOWING_KEYS,
            preInstalled = false
        ),
        buildTheme(
            id = "gaming_dark_neon",
            name = "Dark Neon",
            subtitle = "Acid lime & stealth carbon",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF101412, bgBottom = 0xFF090C0B,
            keyBg = 0xFF1C2320, specialBg = 0xFF141A17,
            keyText = 0xFFE9FFE8, accent = 0xFF63FF8B, enterBottom = 0xFF22C75C,
            tags = setOf(ThemeTag.NEW, ThemeTag.FREE),
            cornerRadius = 8f, borderWidth = 1f, borderColor = 0x5563FF8B,
            shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.RGB_LIGHTING,
            preInstalled = false
        ),
        buildTheme(
            id = "gaming_cyber_glow",
            name = "Cyber Glow",
            subtitle = "Synthwave magenta & teal",
            category = ThemeCategory.GAMING,
            isDark = true,
            bgTop = 0xFF170D28, bgBottom = 0xFF0D0820,
            keyBg = 0xFF24163D, specialBg = 0xFF1A102D,
            keyText = 0xFFFCEBFF, accent = 0xFFFF46B8, enterBottom = 0xFF00E5FF,
            tags = setOf(ThemeTag.TRENDING, ThemeTag.FREE),
            bgImageRes = R.drawable.img_theme_galaxy_bg_1797764102765,
            cornerRadius = 9f, borderWidth = 1f, borderColor = 0x66FF46B8,
            keyAlpha = 0.84f, shadowDp = 2f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.RGB_LIGHTING,
            preInstalled = true
        ),

        // ==================== AESTHETIC (6) ====================
        buildTheme(
            id = "aesthetic_pink_dreams",
            name = "Pink Dreams",
            subtitle = "Cotton candy twilight haze",
            category = ThemeCategory.AESTHETIC,
            isDark = false,
            bgTop = 0xFFFFE5F1, bgBottom = 0xFFE8D5FA,
            keyBg = 0xFFFFFAFC, specialBg = 0xFFEAC8EC,
            keyText = 0xFF422146, accent = 0xFFDB69A8, enterBottom = 0xFFB84988,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 13f, keyAlpha = 0.94f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.SPARKLES,
            preInstalled = true
        ),
        buildTheme(
            id = "aesthetic_blue_sky",
            name = "Blue Sky",
            subtitle = "Fresh horizon & morning dew",
            category = ThemeCategory.AESTHETIC,
            isDark = false,
            bgTop = 0xFFD9F0FF, bgBottom = 0xFFBFE1FA,
            keyBg = 0xFFFBFEFF, specialBg = 0xFFAED3F2,
            keyText = 0xFF15344D, accent = 0xFF398FD1, enterBottom = 0xFF216CA8,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 12f,
            fontId = ThemeFontId.JAKARTA, animation = ThemeAnimationType.BUBBLES,
            preInstalled = false
        ),
        buildTheme(
            id = "aesthetic_purple_galaxy",
            name = "Purple Galaxy",
            subtitle = "Nebula stardust & falling stars",
            category = ThemeCategory.AESTHETIC,
            isDark = true,
            bgTop = 0xFF231340, bgBottom = 0xFF110A26,
            keyBg = 0xFF352159, specialBg = 0xFF251642,
            keyText = 0xFFF4ECFF, accent = 0xFFA77BFF, enterBottom = 0xFF7045D6,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.TRENDING, ThemeTag.POPULAR, ThemeTag.FREE),
            bgImageRes = R.drawable.img_theme_galaxy_bg_1797764102765,
            cornerRadius = 12f, borderWidth = 0.8f, borderColor = 0x55C8A8FF,
            keyAlpha = 0.8f, shadowDp = 2f,
            fontId = ThemeFontId.JAKARTA, animation = ThemeAnimationType.FALLING_STARS,
            preInstalled = true
        ),
        buildTheme(
            id = "aesthetic_sunset",
            name = "Sunset",
            subtitle = "Golden coral dusk gradient",
            category = ThemeCategory.AESTHETIC,
            isDark = false,
            bgTop = 0xFFFFDFC2, bgBottom = 0xFFF7B2BA,
            keyBg = 0xFFFFFAF5, specialBg = 0xFFF2B6A6,
            keyText = 0xFF4B2323, accent = 0xFFE56B4E, enterBottom = 0xFFC2462E,
            tags = setOf(ThemeTag.NEW, ThemeTag.TRENDING, ThemeTag.FREE),
            cornerRadius = 12f, keyAlpha = 0.92f,
            fontId = ThemeFontId.FREDOKA, animation = ThemeAnimationType.ANIMATED_GRADIENT,
            preInstalled = true
        ),
        buildTheme(
            id = "aesthetic_nature_green",
            name = "Nature Green",
            subtitle = "Botanical fern & warm linen",
            category = ThemeCategory.AESTHETIC,
            isDark = false,
            bgTop = 0xFFDCEEE0, bgBottom = 0xFFBCD9C2,
            keyBg = 0xFFF9FCF9, specialBg = 0xFFAECBB4,
            keyText = 0xFF1D3A26, accent = 0xFF3E8458, enterBottom = 0xFF28633E,
            tags = setOf(ThemeTag.FREE),
            cornerRadius = 12f,
            fontId = ThemeFontId.NUNITO, animation = ThemeAnimationType.SPARKLES,
            preInstalled = false
        ),
        buildTheme(
            id = "aesthetic_luxury_black_gold",
            name = "Luxury Black Gold",
            subtitle = "Obsidian velvet & champagne",
            category = ThemeCategory.AESTHETIC,
            isDark = true,
            bgTop = 0xFF141210, bgBottom = 0xFF0A0908,
            keyBg = 0xFF231F1B, specialBg = 0xFF181512,
            keyText = 0xFFF8E9C8, accent = 0xFFD9B25F, enterBottom = 0xFFA67F2E,
            tags = setOf(ThemeTag.FEATURED, ThemeTag.POPULAR, ThemeTag.FREE),
            cornerRadius = 10f, borderWidth = 0.9f, borderColor = 0x66D9B25F,
            shadowDp = 1.5f,
            fontId = ThemeFontId.SPACE_GROTESK, animation = ThemeAnimationType.SPARKLES,
            preInstalled = true
        )
    )
}

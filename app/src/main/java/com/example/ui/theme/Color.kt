package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared semantic accents / artwork tones (independent of mode)
val GoldCrown = Color(0xFFFFCF5C)
val GoldCrownDeep = Color(0xFFF0A62C)
val HeartPink = Color(0xFFFF5FA2)
val SuccessMint = Color(0xFF10B981)
val CardDarkOverlay = Color(0x6E141029)
val CardTransparent = Color(0x00141029)
val OnAccentWhite = Color(0xFFFFFFFF)
val OnImageWhite = Color(0xFFFFFFFF)
val OnImageSecondary = Color(0xE0FFFFFF)

// Theme Accent Definitions
val LavenderPrimary = Color(0xFF7C6CF0)
val LavenderSecondary = Color(0xFFE58AC9)
val LavenderLightTint = Color(0xFF9B7CF4)

val CyanPrimary = Color(0xFF00B8D9)
val CyanSecondary = Color(0xFF38BDF8)
val CyanLightTint = Color(0xFF22D3EE)

val EmeraldPrimary = Color(0xFF10B981)
val EmeraldSecondary = Color(0xFF34D399)
val EmeraldLightTint = Color(0xFF2DD4BF)

val CoralPrimary = Color(0xFFF97316)
val CoralSecondary = Color(0xFFFB7185)
val CoralLightTint = Color(0xFFFB923C)

val AmberPrimary = Color(0xFFEAB308)
val AmberSecondary = Color(0xFFF59E0B)
val AmberLightTint = Color(0xFFFACC15)

// Base Light Mode Canvas & Surface Tokens
val LightCanvas1 = Color(0xFFEEF1FF)
val LightCanvas2 = Color(0xFFE4E8FC)
val LightCanvas3 = Color(0xFFF7F2FC)
val LightGlassFillTop = Color(0xADFFFFFF)      // crisp frosted white
val LightGlassFillBottom = Color(0x88FFFFFF)   // ~53-68% translucent white (mirrors 0.58 feel over tinted canvas)
val LightGlassFillSubtle = Color(0x5CFFFFFF)
val LightGlassBorder = Color(0xCCFFFFFF)
val LightGlassBorderSubtle = Color(0x8CFFFFFF)
val LightTextPrimary = Color(0xFF141625)
val LightTextSecondary = Color(0xFF5A607A)
val LightTextMuted = Color(0xFF757C98)
val LightSheetTop = Color(0xF5F4F6FF)
val LightSheetBottom = Color(0xF5EAEFFC)
val LightScrim = Color(0x47141625)

// Base Dark Mode Canvas & Surface Tokens
val DarkCanvas1 = Color(0xFF0B0D14)
val DarkCanvas2 = Color(0xFF121524)
val DarkCanvas3 = Color(0xFF181426)
val DarkGlassFillTop = Color(0x18FFFFFF)       // ~9% white
val DarkGlassFillBottom = Color(0x0EFFFFFF)    // ~5.5% white (~0.07 feel)
val DarkGlassFillSubtle = Color(0x0AFFFFFF)
val DarkGlassBorder = Color(0x28FFFFFF)        // ~16% white (~0.14 feel)
val DarkGlassBorderSubtle = Color(0x1AFFFFFF)
val DarkTextPrimary = Color(0xFFF5F7FF)
val DarkTextSecondary = Color(0xFF9BA3C2)
val DarkTextMuted = Color(0xFF7D85A6)
val DarkSheetTop = Color(0xF5191C2E)
val DarkSheetBottom = Color(0xF510121E)
val DarkScrim = Color(0x7A05070D)

// Artwork Illustrated Card Colors
val WorkoutTop = Color(0xFF5D7DF2)
val WorkoutBottom = Color(0xFFB56BF0)
val RoadTripSky = Color(0xFF6B4E9B)
val RoadTripSunset = Color(0xFFF79B72)
val RoadTripGold = Color(0xFFFFDA8A)
val RoadTripGround = Color(0xFF2B2342)
val HappyBgTop = Color(0xFFB9DBFF)
val HappyBgBottom = Color(0xFF7AB6F9)
val HappyYellow = Color(0xFFFFDA3E)
val HappyYellowShadow = Color(0xFFF0A81E)
val HappyInk = Color(0xFF2D2518)
val FocusTop = Color(0xFF4757B8)
val FocusBottom = Color(0xFF836AF5)
val PartyTop = Color(0xFFD964B8)
val PartyBottom = Color(0xFF725CF2)
val ElectricTop = Color(0xFF3E68E6)
val ElectricBottom = Color(0xFF8E5FF0)
val AvatarSkin = Color(0xFFF2C6A0)
val AvatarHair = Color(0xFF35263B)
val AvatarShirt = Color(0xFF4D438A)

enum class AppThemeMode(val storageKey: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
}

enum class AppAccentTheme(
    val id: String,
    val title: String,
    val primary: Color,
    val secondary: Color,
    val softTint: Color,
) {
    LAVENDER("lavender", "Lavender Glass", LavenderPrimary, LavenderSecondary, LavenderLightTint),
    CYAN("cyan", "Aurora Cyan", CyanPrimary, CyanSecondary, CyanLightTint),
    EMERALD("emerald", "Emerald Pulse", EmeraldPrimary, EmeraldSecondary, EmeraldLightTint),
    CORAL("coral", "Sunset Coral", CoralPrimary, CoralSecondary, CoralLightTint),
    AMBER("amber", "Royal Amber", AmberPrimary, AmberSecondary, AmberLightTint),
}

@Immutable
data class AeroPalette(
    val isDark: Boolean,
    val accentTheme: AppAccentTheme,
    // Canvas gradient stops
    val canvasStart: Color,
    val canvasMiddle: Color,
    val canvasEnd: Color,
    // Ambient orb glows derived from active theme
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    // Glass cards
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassFillSubtle: Color,
    val glassFillSelectedTop: Color,
    val glassFillSelectedBottom: Color,
    val glassBorder: Color,
    val glassBorderGlow: Color,
    // Typography & icons
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconPrimary: Color,
    val iconMuted: Color,
    // Theme accents
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val activeNavBg: Color,
    val playButtonBgTop: Color,
    val playButtonBgBottom: Color,
    val playButtonIcon: Color,
    // Modals, sheets & drawers
    val sheetTop: Color,
    val sheetBottom: Color,
    val menuSurface: Color,
    val scrim: Color,
)

fun buildAeroPalette(mode: AppThemeMode, accent: AppAccentTheme): AeroPalette {
    val isDark = mode == AppThemeMode.DARK
    return if (isDark) {
        AeroPalette(
            isDark = true,
            accentTheme = accent,
            canvasStart = DarkCanvas1,
            canvasMiddle = DarkCanvas2,
            canvasEnd = DarkCanvas3,
            orbPrimary = accent.primary.copy(alpha = 0.28f),
            orbSecondary = accent.secondary.copy(alpha = 0.22f),
            orbTertiary = accent.softTint.copy(alpha = 0.16f),
            glassFillTop = DarkGlassFillTop,
            glassFillBottom = DarkGlassFillBottom,
            glassFillSubtle = DarkGlassFillSubtle,
            glassFillSelectedTop = accent.primary.copy(alpha = 0.26f),
            glassFillSelectedBottom = accent.secondary.copy(alpha = 0.14f),
            glassBorder = DarkGlassBorder,
            glassBorderGlow = accent.secondary.copy(alpha = 0.55f),
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textMuted = DarkTextMuted,
            iconPrimary = DarkTextPrimary,
            iconMuted = DarkTextSecondary,
            accentPrimary = accent.primary,
            accentSecondary = accent.secondary,
            accentSoft = accent.softTint,
            activeNavBg = accent.primary.copy(alpha = 0.85f),
            playButtonBgTop = OnAccentWhite,
            playButtonBgBottom = accent.primary.copy(alpha = 0.15f).compositeOverWhite(),
            playButtonIcon = accent.primary,
            sheetTop = DarkSheetTop,
            sheetBottom = DarkSheetBottom,
            menuSurface = Color(0xFF1A1E30),
            scrim = DarkScrim,
        )
    } else {
        AeroPalette(
            isDark = false,
            accentTheme = accent,
            canvasStart = LightCanvas1,
            canvasMiddle = LightCanvas2,
            canvasEnd = LightCanvas3,
            orbPrimary = accent.primary.copy(alpha = 0.24f),
            orbSecondary = accent.secondary.copy(alpha = 0.24f),
            orbTertiary = accent.softTint.copy(alpha = 0.18f),
            glassFillTop = LightGlassFillTop,
            glassFillBottom = LightGlassFillBottom,
            glassFillSubtle = LightGlassFillSubtle,
            glassFillSelectedTop = accent.primary.copy(alpha = 0.18f),
            glassFillSelectedBottom = accent.secondary.copy(alpha = 0.12f),
            glassBorder = LightGlassBorder,
            glassBorderGlow = accent.primary.copy(alpha = 0.52f),
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textMuted = LightTextMuted,
            iconPrimary = LightTextPrimary,
            iconMuted = LightTextSecondary,
            accentPrimary = accent.primary,
            accentSecondary = accent.secondary,
            accentSoft = accent.softTint,
            activeNavBg = accent.primary,
            playButtonBgTop = accent.primary,
            playButtonBgBottom = accent.secondary,
            playButtonIcon = OnAccentWhite,
            sheetTop = LightSheetTop,
            sheetBottom = LightSheetBottom,
            menuSurface = Color(0xFFF3F5FF),
            scrim = LightScrim,
        )
    }
}

private fun Color.compositeOverWhite(): Color {
    val a = this.alpha
    return Color(
        red = this.red * a + (1f - a),
        green = this.green * a + (1f - a),
        blue = this.blue * a + (1f - a),
        alpha = 1f,
    )
}

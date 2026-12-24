package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsForLanguage

val LocalAeroPalette = staticCompositionLocalOf {
    buildAeroPalette(AppThemeMode.LIGHT, AppAccentTheme.LAVENDER)
}

object AeroTheme {
    val palette: AeroPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalAeroPalette.current
}

private val AeroShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun AeroWaveTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accentTheme: AppAccentTheme = AppAccentTheme.LAVENDER,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit,
) {
    val palette = buildAeroPalette(themeMode, accentTheme)
    val strings = stringsForLanguage(language)
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = aeroTypographyFor(isArabic = language.isRtl)

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accentPrimary,
            onPrimary = OnAccentWhite,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = OnAccentWhite,
            secondary = palette.accentSecondary,
            onSecondary = OnAccentWhite,
            background = palette.canvasStart,
            onBackground = palette.textPrimary,
            surface = palette.sheetTop,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassFillTop,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassBorder,
        )
    } else {
        lightColorScheme(
            primary = palette.accentPrimary,
            onPrimary = OnAccentWhite,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = OnAccentWhite,
            secondary = palette.accentSecondary,
            onSecondary = OnAccentWhite,
            background = palette.canvasStart,
            onBackground = palette.textPrimary,
            surface = palette.sheetTop,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassFillTop,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassBorder,
        )
    }

    CompositionLocalProvider(
        LocalAeroPalette provides palette,
        LocalAppLanguage provides language,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AeroShapes,
            content = content,
        )
    }
}

package dev.timray.messager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color


@Immutable
data class ColorFamily(
    val color: Color,
    val onColor: Color,
    val colorContainer: Color,
    val onColorContainer: Color
)

val unspecified_scheme = ColorFamily(
    Color.Unspecified, Color.Unspecified, Color.Unspecified, Color.Unspecified
)


@Deprecated("Use LocalTheme.colorScheme.")
val LocalColorScheme = compositionLocalOf { ColorSchemes.getColorScheme() }


@Deprecated("Use LocalTheme.typography.", replaceWith = ReplaceWith("LocalTheme.current.typography"))
val LocalTypography = compositionLocalOf { AppTypography }

data class AppTheme(
    val isDarkTheme: Boolean = false,
    val colorScheme: ExtendedColorScheme = ColorSchemes.getColorScheme(),
    val palettes: Palettes = Palettes(),
    val typography: Typography = Typography(),
    val shapes: Shapes = Shapes(),
)

val LocalTheme = compositionLocalOf { AppTheme() }


@Composable
fun MessageRTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable() () -> Unit
) {
    val colorScheme = ColorSchemes.rememberColorScheme(isDark = darkTheme)
    val theme = AppTheme(
        isDarkTheme = darkTheme,
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        palettes = ColorSchemes.rememberPalettes(isDark = darkTheme)
    )

    MaterialTheme(
        colorScheme = colorScheme.materialColorScheme,
        typography = AppTypography,
        content = {
            CompositionLocalProvider(
                LocalColorScheme provides colorScheme,
                LocalTypography provides AppTypography,
                LocalTheme provides theme,
            ) {
                content()
            }
        }
    )
}


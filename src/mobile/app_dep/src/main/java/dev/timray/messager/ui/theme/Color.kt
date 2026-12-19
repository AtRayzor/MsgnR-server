package dev.timray.messager.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dynamiccolor.ExtendedDynamicScheme
import dynamiccolor.Variant
import hct.Hct
import palettes.TonalPalette
import scheme.SchemeCmf
import scheme.SchemeContent
import scheme.SchemeExpressive
import scheme.SchemeFidelity
import scheme.SchemeFruitSalad
import scheme.SchemeMonochrome
import scheme.SchemeNeutral
import scheme.SchemeRainbow

val lightColorScheme = ColorScheme(
    primary = Color(0xFF38608F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2E4FF),
    onPrimaryContainer = Color(0xFF1D4875),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F8),
    onSecondaryContainer = Color(0xFF3C4858),
    tertiary = Color(0xFF6C5677),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4D9FF),
    onTertiaryContainer = Color(0xFF533F5F),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E),
    surfaceDim = Color(0xFFD8DAE0),
    surfaceBright = Color(0xFFF8F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEDF4),
    surfaceContainerHigh = Color(0xFFE7E8EE),
    surfaceContainerHighest = Color(0xFFE1E2E8),
    surfaceTint = Color(0xFF38608F),
    inverseSurface = Color(0xFF2E3035),
    inverseOnSurface = Color(0xFFEFF0F7),
    inversePrimary = Color(0xFFA2C9FE),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C6CF),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFD2E4FF),
    primaryFixedDim = Color(0xFFA2C9FE),
    onPrimaryFixed = Color(0xFF001C38),
    onPrimaryFixedVariant = Color(0xFF1D4875),
    secondaryFixed = Color(0xFFD7E3F8),
    secondaryFixedDim = Color(0xFFBBC7DB),
    onSecondaryFixed = Color(0xFF101C2B),
    onSecondaryFixedVariant = Color(0xFF3C4858),
    tertiaryFixed = Color(0xFFF4D9FF),
    tertiaryFixedDim = Color(0xFFD8BDE4),
    onTertiaryFixed = Color(0xFF261431),
    onTertiaryFixedVariant = Color(0xFF533F5F),
)

val darkColorScheme = ColorScheme(
    primary = Color(0xFFA2C9FE),
    onPrimary = Color(0xFF00325B),
    primaryContainer = Color(0xFF1D4875),
    onPrimaryContainer = Color(0xFFD2E4FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF263141),
    secondaryContainer = Color(0xFF3C4858),
    onSecondaryContainer = Color(0xFFD7E3F8),
    tertiary = Color(0xFFD8BDE4),
    onTertiary = Color(0xFF3C2947),
    tertiaryContainer = Color(0xFF533F5F),
    onTertiaryContainer = Color(0xFFF4D9FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111418),
    onBackground = Color(0xFFE1E2E8),
    surface = Color(0xFF111418),
    onSurface = Color(0xFFE1E2E8),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C6CF),
    surfaceDim = Color(0xFF111418),
    surfaceBright = Color(0xFF37393E),
    surfaceContainerLowest = Color(0xFF0B0E13),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF272A2F),
    surfaceContainerHighest = Color(0xFF32353A),
    surfaceTint = Color(0xFFA2C9FE),
    inverseSurface = Color(0xFFE1E2E8),
    inverseOnSurface = Color(0xFF2E3035),
    inversePrimary = Color(0xFF38608F),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFD2E4FF),
    primaryFixedDim = Color(0xFFA2C9FE),
    onPrimaryFixed = Color(0xFF001C38),
    onPrimaryFixedVariant = Color(0xFF1D4875),
    secondaryFixed = Color(0xFFD7E3F8),
    secondaryFixedDim = Color(0xFFBBC7DB),
    onSecondaryFixed = Color(0xFF101C2B),
    onSecondaryFixedVariant = Color(0xFF3C4858),
    tertiaryFixed = Color(0xFFF4D9FF),
    tertiaryFixedDim = Color(0xFFD8BDE4),
    onTertiaryFixed = Color(0xFF261431),
    onTertiaryFixedVariant = Color(0xFF533F5F),
)

val successLight = Color(0xFF426834)
val onSuccessLight = Color(0xFFFFFFFF)
val successContainerLight = Color(0xFFC3EFAD)
val onSuccessContainerLight = Color(0xFF2B4F1E)
val warningLight = Color(0xFF865319)
val onWarningLight = Color(0xFFFFFFFF)
val warningContainerLight = Color(0xFFFFDCBE)
val onWarningContainerLight = Color(0xFF6A3C01)
val infoLight = Color(0xFF0B6780)
val onInfoLight = Color(0xFFFFFFFF)
val infoContainerLight = Color(0xFFBAEAFF)
val onInfoContainerLight = Color(0xFF004D62)

val successDark = Color(0xFFA7D293)
val onSuccessDark = Color(0xFF143809)
val successContainerDark = Color(0xFF2B4F1E)
val onSuccessContainerDark = Color(0xFFC3EFAD)
val warningDark = Color(0xFFFDB975)
val onWarningDark = Color(0xFF4A2800)
val warningContainerDark = Color(0xFF6A3C01)
val onWarningContainerDark = Color(0xFFFFDCBE)
val infoDark = Color(0xFF89D0ED)
val onInfoDark = Color(0xFF003544)
val infoContainerDark = Color(0xFF004D62)
val onInfoContainerDark = Color(0xFFBAEAFF)

class ExtendedColorScheme(
    val materialColorScheme: ColorScheme,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
) {
    val primary: Color = materialColorScheme.primary
    val onPrimary: Color = materialColorScheme.onPrimary
    val primaryContainer: Color = materialColorScheme.primaryContainer
    val onPrimaryContainer: Color = materialColorScheme.onPrimaryContainer
    val inversePrimary: Color = materialColorScheme.inversePrimary
    val secondary: Color = materialColorScheme.secondary
    val onSecondary: Color = materialColorScheme.onSecondary
    val secondaryContainer: Color = materialColorScheme.secondaryContainer
    val onSecondaryContainer: Color = materialColorScheme.onSecondaryContainer
    val tertiary: Color = materialColorScheme.tertiary
    val onTertiary: Color = materialColorScheme.onTertiary
    val tertiaryContainer: Color = materialColorScheme.tertiaryContainer
    val onTertiaryContainer: Color = materialColorScheme.tertiaryContainer
    val background: Color = materialColorScheme.background
    val onBackground: Color = materialColorScheme.onBackground
    val surface: Color = materialColorScheme.surface
    val onSurface: Color = materialColorScheme.onSurface
    val surfaceVariant: Color = materialColorScheme.surfaceVariant
    val onSurfaceVariant: Color = materialColorScheme.onSurfaceVariant
    val surfaceTint: Color = materialColorScheme.surfaceTint
    val inverseSurface: Color = materialColorScheme.inverseSurface
    val inverseOnSurface: Color = materialColorScheme.inverseOnSurface
    val error: Color = materialColorScheme.error
    val onError: Color = materialColorScheme.onError
    val errorContainer: Color = materialColorScheme.errorContainer
    val onErrorContainer: Color = materialColorScheme.onErrorContainer
    val outline: Color = materialColorScheme.outline
    val outlineVariant: Color = materialColorScheme.outlineVariant
    val scrim: Color = materialColorScheme.scrim
    val surfaceBright: Color = materialColorScheme.surfaceBright
    val surfaceDim: Color = materialColorScheme.surfaceDim
    val surfaceContainer: Color = materialColorScheme.surfaceContainer
    val surfaceContainerHigh: Color = materialColorScheme.surfaceContainerHigh
    val surfaceContainerHighest: Color = materialColorScheme.surfaceContainerHighest
    val surfaceContainerLow: Color = materialColorScheme.surfaceContainerLow
    val surfaceContainerLowest: Color = materialColorScheme.surfaceContainerHighest
    val primaryFixed: Color = materialColorScheme.primaryFixed
    val primaryFixedDim: Color = materialColorScheme.primaryFixedDim
    val onPrimaryFixed: Color = materialColorScheme.onPrimaryFixed
    val onPrimaryFixedVariant: Color = materialColorScheme.onPrimaryFixedVariant
    val secondaryFixed: Color = materialColorScheme.secondaryFixed
    val secondaryFixedDim: Color = materialColorScheme.secondaryFixedDim
    val onSecondaryFixed: Color = materialColorScheme.onSecondaryFixedVariant
    val onSecondaryFixedVariant: Color = materialColorScheme.onSecondaryFixedVariant
    val tertiaryFixed: Color = materialColorScheme.tertiaryFixed
    val tertiaryFixedDim: Color = materialColorScheme.tertiaryFixedDim
    val onTertiaryFixed: Color = materialColorScheme.onTertiaryFixed
    val onTertiaryFixedVariant: Color = materialColorScheme.onTertiaryFixedVariant
}

class Palette(
    val l0: Color = Color.Unspecified,
    val l5: Color = Color.Unspecified,
    val l10: Color = Color.Unspecified,
    val l15: Color = Color.Unspecified,
    val l20: Color = Color.Unspecified,
    val l25: Color = Color.Unspecified,
    val l30: Color = Color.Unspecified,
    val l35: Color = Color.Unspecified,
    val l40: Color = Color.Unspecified,
    val l50: Color = Color.Unspecified,
    val l60: Color = Color.Unspecified,
    val l70: Color = Color.Unspecified,
    val l80: Color = Color.Unspecified,
    val l90: Color = Color.Unspecified,
    val l95: Color = Color.Unspecified,
    val l98: Color = Color.Unspecified,
    val l99: Color = Color.Unspecified,
    val l100: Color = Color.Unspecified,
)

class Palettes(
    val primary: Palette = Palette(),
    val secondary: Palette = Palette(),
    val tertiary: Palette = Palette(),
    val neutral: Palette = Palette(),
    val neutralVariant: Palette = Palette(),
    val error: Palette = Palette(),
    val success: Palette = Palette(),
    val info: Palette = Palette(),
    val warning: Palette = Palette(),
)

//  [0, 5, 10, 15, 20, 25, 30, 35, 40, 50, 60, 70, 80, 90, 95, 98, 99, 100];

private const val DEFAULT_SOURCE_COLOR_ARGB = 0xFF5279A9
private const val DEFAULT_CONTRAST_LEVEL = 0.0

object ColorSchemes {
    @Composable
    private fun rememberDynamicColorScheme(
        sourceColor: Color = Color(DEFAULT_SOURCE_COLOR_ARGB),
        variant: Variant = Variant.CONTENT,
        isDark: Boolean = false,
    ) = remember { getDynamicScheme(sourceColor, variant, isDark) }

    @Composable
    fun rememberColorScheme(
        sourceColor: Color = Color(DEFAULT_SOURCE_COLOR_ARGB),
        isDark: Boolean = false,
    ): ExtendedColorScheme {
        val dynamicScheme = rememberDynamicColorScheme(sourceColor = sourceColor, isDark = isDark)

        return remember(isDark) {
            getColorScheme(
                isDark,
                dynamicScheme = dynamicScheme,
            )
        }
    }

    @Composable
    fun rememberPalettes(
        sourceColor: Color = Color(DEFAULT_SOURCE_COLOR_ARGB),
        isDark: Boolean = false,
    ): Palettes {
        val dynamicScheme = rememberDynamicColorScheme(sourceColor = sourceColor, isDark = isDark)

        return remember(sourceColor, isDark) {
            generatePalettes(scheme = dynamicScheme)
        }
    }


    fun generatePalettes(scheme: ExtendedDynamicScheme): Palettes {
        return Palettes(
            primary = generatePalette(scheme.primaryPalette),
            secondary = generatePalette(scheme.secondaryPalette),
            tertiary = generatePalette(scheme.tertiaryPalette),
            neutral = generatePalette(scheme.neutralPalette),
            neutralVariant = generatePalette(scheme.neutralPalette),
            error = generatePalette(scheme.errorPalette),
            success = generatePalette(scheme.successPalette),
            info = generatePalette(scheme.infoPalette),
            warning = generatePalette(scheme.warningPalette),
        )
    }

    private fun generatePalette(tonalPalette: TonalPalette): Palette {
        return Palette(
            l0 = Color(tonalPalette.tone(0)),
            l5 = Color(tonalPalette.tone(5)),
            l10 = Color(tonalPalette.tone(10)),
            l15 = Color(tonalPalette.tone(15)),
            l20 = Color(tonalPalette.tone(20)),
            l25 = Color(tonalPalette.tone(25)),
            l30 = Color(tonalPalette.tone(30)),
            l35 = Color(tonalPalette.tone(35)),
            l40 = Color(tonalPalette.tone(40)),
            l50 = Color(tonalPalette.tone(50)),
            l60 = Color(tonalPalette.tone(60)),
            l70 = Color(tonalPalette.tone(70)),
            l80 = Color(tonalPalette.tone(80)),
            l90 = Color(tonalPalette.tone(90)),
            l95 = Color(tonalPalette.tone(95)),
            l98 = Color(tonalPalette.tone(98)),
            l99 = Color(tonalPalette.tone(99)),
            l100 = Color(tonalPalette.tone(100))
        )
    }

    fun getDynamicScheme(
        sourceColor: Color = Color(DEFAULT_SOURCE_COLOR_ARGB),
        variant: Variant = Variant.CONTENT,
        isDark: Boolean = false,
    ): ExtendedDynamicScheme {
        val sourceColorHtc = Hct.fromInt(sourceColor.toArgb())

        return when (variant) {
            Variant.MONOCHROME -> SchemeMonochrome(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.NEUTRAL -> SchemeNeutral(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.TONAL_SPOT -> SchemeNeutral(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.VIBRANT -> SchemeNeutral(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.EXPRESSIVE -> SchemeExpressive(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.FIDELITY -> SchemeFidelity(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.CONTENT -> SchemeContent(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.RAINBOW -> SchemeRainbow(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.FRUIT_SALAD -> SchemeFruitSalad(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

            Variant.CMF -> SchemeCmf(
                sourceColorHct = sourceColorHtc,
                isDark = isDark,
                contrastLevel = DEFAULT_CONTRAST_LEVEL,
            )

        }
    }

    fun getColorScheme(
        isDark: Boolean = false,
        dynamicScheme: ExtendedDynamicScheme = getDynamicScheme(isDark = isDark),
    ): ExtendedColorScheme {
        return ExtendedColorScheme(
            materialColorScheme = generateMaterialScheme(dynamicScheme),
            info = Color(dynamicScheme.info),
            onInfo = Color(dynamicScheme.onInfo),
            infoContainer = Color(dynamicScheme.onInfoContainer),
            onInfoContainer = Color(dynamicScheme.onInfoContainer),
            warning = Color(dynamicScheme.warning),
            onWarning = Color(dynamicScheme.onWarning),
            warningContainer = Color(dynamicScheme.warningContainer),
            onWarningContainer = Color(dynamicScheme.onWarningContainer),
            success = Color(dynamicScheme.success),
            onSuccess = Color(dynamicScheme.onSuccess),
            successContainer = Color(dynamicScheme.onSuccessContainer),
            onSuccessContainer = Color(dynamicScheme.onSuccessContainer),
        )

        /*return if (!isDark) ExtendedColorScheme(
            materialColorScheme = lightColorScheme,
            success = successLight,
            onSuccess = onSuccessLight,
            successContainer = successContainerLight,
            onSuccessContainer = onSuccessContainerLight,
            info = infoLight,
            onInfo = onInfoLight,
            infoContainer = infoContainerLight,
            onInfoContainer = onInfoContainerLight,
            warning = warningLight,
            onWarning = onWarningLight,
            warningContainer = onWarningContainerLight,
            onWarningContainer = onWarningContainerLight,
        ) else ExtendedColorScheme(
            materialColorScheme = darkColorScheme,
            success = successDark,
            onSuccess = onSuccessDark,
            successContainer = successContainerDark,
            onSuccessContainer = onSuccessContainerDark,
            info = infoDark,
            onInfo = onInfoDark,
            infoContainer = infoContainerDark,
            onInfoContainer = onInfoContainerDark,
            warning = warningDark,
            onWarning = onWarningDark,
            warningContainer = onWarningContainerDark,
            onWarningContainer = onWarningContainerDark,
        )*/
    }

    private fun generateMaterialScheme(scheme: ExtendedDynamicScheme): ColorScheme {
        return ColorScheme(
            primary = Color(scheme.primary),
            onPrimary = Color(scheme.onPrimary),
            primaryContainer = Color(scheme.primaryContainer),
            onPrimaryContainer = Color(scheme.onPrimaryContainer),
            secondary = Color(scheme.secondary),
            onSecondary = Color(scheme.onSecondary),
            secondaryContainer = Color(scheme.secondaryContainer),
            onSecondaryContainer = Color(scheme.onSecondaryContainer),
            tertiary = Color(scheme.tertiary),
            onTertiary = Color(scheme.onTertiary),
            tertiaryContainer = Color(scheme.tertiaryContainer),
            onTertiaryContainer = Color(scheme.onTertiaryContainer),
            error = Color(scheme.error),
            onError = Color(scheme.onError),
            errorContainer = Color(scheme.errorContainer),
            onErrorContainer = Color(scheme.onErrorContainer),
            background = Color(scheme.background),
            onBackground = Color(scheme.onBackground),
            surface = Color(scheme.surface),
            onSurface = Color(scheme.onSurface),
            surfaceVariant = Color(scheme.surfaceVariant),
            onSurfaceVariant = Color(scheme.onSurfaceVariant),
            surfaceDim = Color(scheme.surfaceDim),
            surfaceBright = Color(scheme.surfaceBright),
            surfaceContainerLowest = Color(scheme.surfaceContainerLowest),
            surfaceContainerLow = Color(scheme.surfaceContainerLow),
            surfaceContainer = Color(scheme.surfaceContainer),
            surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
            surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
            surfaceTint = Color(scheme.surfaceTint),
            inverseSurface = Color(scheme.inverseSurface),
            inverseOnSurface = Color(scheme.inverseOnSurface),
            inversePrimary = Color(scheme.inversePrimary),
            outline = Color(scheme.outline),
            outlineVariant = Color(scheme.outlineVariant),
            scrim = Color(scheme.scrim),
            primaryFixed = Color(scheme.primaryFixed),
            primaryFixedDim = Color(scheme.primaryFixed),
            onPrimaryFixed = Color(scheme.onPrimaryFixed),
            onPrimaryFixedVariant = Color(scheme.onPrimaryFixedVariant),
            secondaryFixed = Color(scheme.secondaryFixed),
            secondaryFixedDim = Color(scheme.secondaryFixed),
            onSecondaryFixed = Color(scheme.onSecondaryFixedVariant),
            onSecondaryFixedVariant = Color(scheme.onSecondaryFixedVariant),
            tertiaryFixed = Color(scheme.tertiaryFixed),
            tertiaryFixedDim = Color(scheme.tertiaryFixedDim),
            onTertiaryFixed = Color(scheme.onTertiaryFixed),
            onTertiaryFixedVariant = Color(scheme.onTertiaryFixedVariant),
        )
    }
}

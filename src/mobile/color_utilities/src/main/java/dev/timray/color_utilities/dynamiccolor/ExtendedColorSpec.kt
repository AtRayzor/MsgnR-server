package dev.timray.color_utilities.dynamiccolor

import dynamiccolor.ColorSpec2026
import dynamiccolor.DynamicColor
import dynamiccolor.DynamicScheme
import dynamiccolor.ExtendedColorSpec
import dynamiccolor.ExtendedDynamicScheme
import dynamiccolor.ToneDeltaPair
import dynamiccolor.Variant
import hct.Hct
import palettes.TonalPalette

class ExtendedColorSpec2026 : ColorSpec2026(), ExtendedColorSpec {
    private fun notificationColor(
        name: String,
        palette: (ExtendedDynamicScheme) -> TonalPalette,
        pair: () -> Pair<DynamicColor, DynamicColor>,
        platform: DynamicScheme.Platform = DynamicScheme.Platform.PHONE
    ): DynamicColor {

        return DynamicColor(
            name = name,
            palette = palette,
            tone = { tMaxC(it.errorPalette) },
            isBackground = true,
            background = { highestSurface(it) },
            contrastCurve = { getContrastCurve(4.5) },
            toneDeltaPair = {
                val (roleA, roleB) = pair()

                if (platform == DynamicScheme.Platform.PHONE) {
                    ToneDeltaPair(
                        roleA,
                        roleB,
                        5.0,
                        ToneDeltaPair.TonePolarity.RELATIVE_LIGHTER,
                        constraint = ToneDeltaPair.DeltaConstraint.FARTHER,
                    )
                } else {
                    null
                }
            },
        )
    }

    private fun oneNotificationColor(
        name: String,
        palette: (ExtendedDynamicScheme) -> TonalPalette,
        background: () -> DynamicColor
    ): DynamicColor {

        return DynamicColor(
            name = "on_$name",
            palette = palette,
            background = { background() },
            contrastCurve = { getContrastCurve(6.0) },
        )
    }

    private fun notificationColorContainer(
        name: String,
        palette: (ExtendedDynamicScheme) -> TonalPalette,
    ): DynamicColor {

        return DynamicColor(
            name = "${name}_container",
            palette = palette,
            tone = {
                val p = palette(it)
                if (it.isDark) tMinC(palette = p) else tMaxC(palette = p)
            },
            isBackground = true,
            background = { highestSurface(it) },
            contrastCurve = { if (it.contrastLevel > 0) getContrastCurve(1.5) else null },
        )
    }

    private fun onNotificationColorContainer(
        name: String,
        palette: (ExtendedDynamicScheme) -> TonalPalette,
        background: () -> DynamicColor,
    ): DynamicColor {
        return DynamicColor(
            name = "on_${name}_container",
            palette = palette,
            background = { background() },
            contrastCurve = { getContrastCurve(6.0) },
        )
    }

    override val info: DynamicColor
        get() = notificationColor(
            "info",
            palette = { it.infoPalette },
            pair = { infoContainer to info })

    override val onInfo: DynamicColor
        get() = oneNotificationColor("info", palette = { it.infoPalette }, background = { info })

    override val infoContainer: DynamicColor
        get() = notificationColorContainer("info", palette = { it.infoPalette })


    override val onInfoContainer: DynamicColor
        get() = onNotificationColorContainer(
            "info",
            palette = { it.infoPalette },
            background = { infoContainer })

    override val success: DynamicColor
        get() = notificationColor(
            "success",
            palette = { it.successPalette },
            pair = { successContainer to success })

    override val onSuccess: DynamicColor
        get() = oneNotificationColor(
            "success",
            palette = { it.successPalette },
            background = { success })

    override val successContainer: DynamicColor
        get() = notificationColorContainer("success", palette = { it.successPalette })


    override val onSuccessContainer: DynamicColor
        get() = onNotificationColorContainer(
            "success",
            palette = { it.successPalette },
            background = { successContainer })

    override val warning: DynamicColor
        get() = notificationColor(
            "warning",
            palette = { it.warningPalette },
            pair = { warningContainer to warning })

    override val onWarning: DynamicColor
        get() = oneNotificationColor(
            "warning",
            palette = { it.warningPalette },
            background = { warning })

    override val warningContainer: DynamicColor
        get() = notificationColorContainer("warning", palette = { it.warningPalette })


    override val onWarningContainer: DynamicColor
        get() = onNotificationColorContainer(
            "warning",
            palette = { it.warningPalette },
            background = { warningContainer })


    override fun getInfoPalette(
        variant: Variant,
        sourceColorHct: Hct,
        isDark: Boolean,
        platform: DynamicScheme.Platform,
        contrastLevel: Double
    ): TonalPalette {
        return TonalPalette.fromHueAndChroma(225.4, 51.1)
    }

    override fun getSuccessPalette(
        variant: Variant,
        sourceColorHct: Hct,
        isDark: Boolean,
        platform: DynamicScheme.Platform,
        contrastLevel: Double
    ): TonalPalette {
        return TonalPalette.fromHueAndChroma(140.2, 59.6)
    }

    override fun getWarningPalette(
        variant: Variant,
        sourceColorHct: Hct,
        isDark: Boolean,
        platform: DynamicScheme.Platform,
        contrastLevel: Double
    ): TonalPalette {
        return TonalPalette.fromHueAndChroma(63.6, 54.3)
    }

}
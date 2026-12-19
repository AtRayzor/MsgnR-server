/*
 * Copyright 2022 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package scheme

import dev.timray.color_utilities.dynamiccolor.ExtendedColorSpec2026
import dynamiccolor.ColorSpec.SpecVersion
import dynamiccolor.ColorSpecs
import dynamiccolor.ExtendedDynamicScheme
import dynamiccolor.Variant
import hct.Hct

/** A monochrome theme, colors are purely black / white / gray. */
class SchemeMonochrome(
    sourceColorHctList: List<Hct>,
    isDark: Boolean,
    contrastLevel: Double,
    specVersion: SpecVersion = DEFAULT_SPEC_VERSION,
    platform: Platform = DEFAULT_PLATFORM,
) :
    ExtendedDynamicScheme(
        sourceColorHctList,
        Variant.MONOCHROME,
        isDark,
        contrastLevel,
        platform,
        specVersion,
        primaryPalette = ColorSpecs.get(specVersion)
            .getPrimaryPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        secondaryPalette = ColorSpecs.get(specVersion)
            .getSecondaryPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        tertiaryPalette = ColorSpecs.get(specVersion)
            .getTertiaryPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        neutralPalette = ColorSpecs.get(specVersion)
            .getNeutralPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        neutralVariantPalette = ColorSpecs.get(specVersion)
            .getNeutralVariantPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        errorPalette = ColorSpecs.get(specVersion)
            .getErrorPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        infoPalette = ExtendedColorSpec2026()
            .getInfoPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        successPalette = ExtendedColorSpec2026()
            .getSuccessPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
        warningPalette = ExtendedColorSpec2026()
            .getWarningPalette(
                Variant.MONOCHROME,
                sourceColorHctList.first(),
                isDark,
                platform,
                contrastLevel,
            ),
    ) {
    constructor(
        sourceColorHct: Hct,
        isDark: Boolean,
        contrastLevel: Double,
        specVersion: SpecVersion = DEFAULT_SPEC_VERSION,
        platform: Platform = DEFAULT_PLATFORM,
    ) : this(listOf(sourceColorHct), isDark, contrastLevel, specVersion, platform)
}

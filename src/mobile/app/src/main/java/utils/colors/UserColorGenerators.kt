package utils.colors

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

fun generateUserColor(
    identifier: String,
    saturation: Float = 0.55f,
    lightness: Float = 0.45f,
): Color {
    val random =
        identifier.let { identifier ->
            val normalized = identifier.trim().uppercase()
            Random(normalized.hashCode()).nextInt()
        }

    val hue = Math.floorMod(random, 360).toFloat()

    return Color.hsl(
        hue = hue,
        saturation = saturation,
        lightness = lightness,
    )
}

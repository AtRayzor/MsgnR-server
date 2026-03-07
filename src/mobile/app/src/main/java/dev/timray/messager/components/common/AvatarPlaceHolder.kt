package dev.timray.messager.components.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalTypography
import kotlin.math.abs

enum class AvatarSize {
    Small, Medium, Large
}


private fun String.toHslColor(saturation: Float = 0.5f, lightness: Float = 0.4f): Color {
    val hue = abs((hashCode() % 360)).toFloat()
    return Color.hsl(hue = hue, saturation = saturation, lightness = lightness)
}

@Composable
fun AvatarPlaceHolder(
    displayName: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Small,
    textStyle: TextStyle? = null,
) {
    val sizeDp = when (size) {
        AvatarSize.Small -> 20.dp
        AvatarSize.Medium -> 28.dp
        AvatarSize.Large -> 40.dp
    }
    val defaultTextStyle = when (size) {
        AvatarSize.Small -> LocalTypography.current.labelMedium
        AvatarSize.Medium -> LocalTypography.current.labelLarge
        AvatarSize.Large -> LocalTypography.current.bodyLarge
    }

    Box(modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        val color = displayName.toHslColor()
        val initial = displayName.firstOrNull()?.uppercaseChar()
            ?: error("The users display name may not be empty.")
        Image(
            painter = ColorPainter(color),
            modifier = Modifier.clip(CircleShape),
            contentDescription = "Avatar",
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(SolidColor(color))
        }
        Text(
            text = String(charArrayOf(initial)),
            style = textStyle ?: defaultTextStyle,
            color = Color.White
        )
    }
}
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


private fun String.toHslColor(saturation: Float = 0.5f, lightness: Float = 0.4f): Color {
    val hue = (hashCode() % 360).toFloat()
    return Color.hsl(hue = hue, saturation = saturation, lightness = lightness)
}

@Composable
fun AvatarPlaceHolder(
    displayName: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        val color = displayName.toHslColor()
        val initial = displayName.firstOrNull()?.uppercaseChar()
            ?: error("The users display name may not be empty.")
        Image(
            painter = ColorPainter(color),
            modifier = Modifier.clip(CircleShape),
            contentDescription = "Avatar"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(SolidColor(color))
        }
        Text(text = String(charArrayOf(initial)), style = textStyle, color = Color.White)
    }
}
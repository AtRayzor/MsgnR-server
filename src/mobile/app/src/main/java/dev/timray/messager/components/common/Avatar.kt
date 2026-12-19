package dev.timray.messager.components.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.screens.chats.components.messages.rememberImageModel
import dev.timray.messager.ui.theme.LocalTheme
import utils.colors.generateUserColor
import kotlin.math.abs

enum class AvatarSize {
    XSmall,
    Small,
    Medium,
    Large,
    XLarge,
    XXLarge,
}

private fun mapSizeToDp(size: AvatarSize) =
    when (size) {
        AvatarSize.XSmall -> 20.dp
        AvatarSize.Small -> 28.dp
        AvatarSize.Medium -> 40.dp
        AvatarSize.Large -> 60.dp
        AvatarSize.XLarge -> 80.dp
        AvatarSize.XXLarge -> 100.dp
    }

@Composable
fun AvatarPlaceHolder(
    displayName: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Small,
    textStyle: TextStyle? = null,
    fallbackColor: Color,
) {
    val theme = LocalTheme.current.typography
    val defaultTextStyle =
        when (size) {
            AvatarSize.XSmall -> theme.labelMedium
            AvatarSize.Small -> theme.labelMedium
            AvatarSize.Medium -> theme.labelLarge
            AvatarSize.Large -> theme.bodyLarge
            AvatarSize.XLarge -> theme.displayMedium
            AvatarSize.XXLarge -> theme.displayMedium
        }

    Box(modifier.size(mapSizeToDp(size)), contentAlignment = Alignment.Center) {
        val initial =
            displayName.firstOrNull()?.uppercaseChar()
                ?: error("The users display name may not be empty.")
        Image(
            painter = ColorPainter(fallbackColor),
            modifier = Modifier.clip(CircleShape),
            contentDescription = "Avatar",
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(SolidColor(fallbackColor))
        }
        Text(
            text = String(charArrayOf(initial)),
            style = textStyle ?: defaultTextStyle,
            color = Color.White,
        )
    }
}

interface AvatarFallbackScope {
    val displayName: String
    val size: AvatarSize
    val fallbackColor: Color
}

private data class AvatarFallbackScopeImpl(
    override val displayName: String,
    override val size: AvatarSize,
    override val fallbackColor: Color,
) : AvatarFallbackScope

@Composable
private fun AvatarFallbackScope.DefaultAvatarFallback() {
    AvatarPlaceHolder(
        displayName = displayName,
        size = size,
        fallbackColor = fallbackColor,
    )
}

@Composable
fun Avatar(
    displayName: String,
    modifier: Modifier = Modifier,
    source: PhotoInfo? = null,
    onClick: () -> Unit = {},
    fallback: @Composable AvatarFallbackScope.() -> Unit = { DefaultAvatarFallback() },
    fallbackColor: Color,
    size: AvatarSize = AvatarSize.Small,
) {
    val outerModifier =
        Modifier
            .clickable(onClick = onClick, enabled = true)
            .size(mapSizeToDp(size)) then modifier
    Box(modifier = outerModifier) {
        if (source != null) {
            AsyncImage(
                modifier = Modifier.clip(CircleShape),
                model = rememberImageModel(source.src),
                contentDescription = source.altText,
                contentScale = ContentScale.Crop,
            )
        } else {
            AvatarFallbackScopeImpl(
                size = size,
                displayName = displayName,
                fallbackColor = fallbackColor,
            ).apply { fallback() }
        }
    }
}

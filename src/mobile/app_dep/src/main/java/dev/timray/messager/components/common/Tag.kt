package dev.timray.messager.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme

data class TagColors(
    val container: Color,
    val content: Color,
)

object TagDefaults {
    @Composable
    fun colors(): TagColors {
        val theme = LocalTheme.current

        return remember(Unit) {
            TagColors(
                container = theme.colorScheme.primaryContainer,
                content = theme.colorScheme.onPrimaryContainer,
            )
        }
    }

    @Composable
    internal fun textStyle(): TextStyle {
        val theme = LocalTheme.current
        val contentColor = colors().content

        return remember(Unit) {
            theme.typography.labelMedium.copy(color = contentColor)
        }
    }

    @Composable
    internal fun shape(): Shape{
        val theme = LocalTheme.current

        return theme.shapes.small
    }
}

@Composable
fun Tag(
    text: String,
    colors: TagColors = TagDefaults.colors(),
) {
    Box(
        modifier = Modifier
            .clip(shape = TagDefaults.shape() )
            .background(color = colors.container)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TagDefaults.textStyle())
    }
}

@Preview
@Composable
private fun Preview() {
    MessageRTheme() {
        val theme = LocalTheme.current

        Box(
            modifier =
                Modifier
                    .background(color = theme.colorScheme.background)
                    .fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Tag("System")
        }
    }
}
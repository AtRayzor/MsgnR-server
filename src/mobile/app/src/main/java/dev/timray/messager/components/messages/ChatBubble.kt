package dev.timray.messager.components.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography
import kotlin.math.abs

fun generateColor(id: String, title: String): Color {
    val hash = id.hashCode() + 17 * title.hashCode()
    val hue = abs(hash % 360)
    return Color.hsl(hue.toFloat(), 0.5f, 0.4f)
}

enum class MemberType {
    User, Contact
}

@Composable
fun ChatBubble(
    id: String,
    title: String,
    time: String,
    modifier: Modifier = Modifier,
    memberType: MemberType = MemberType.Contact,
    content: @Composable () -> Unit
) {
    val fontColor = when (memberType) {
        MemberType.User -> LocalColorScheme.current.onPrimaryContainer
        MemberType.Contact -> generateColor(id, title)
    }
    val backgroundColor = when (memberType) {
        MemberType.User -> LocalColorScheme.current.primaryContainer
        MemberType.Contact -> LocalColorScheme.current.surfaceContainer
    }
    val dateColor = when (memberType) {
        MemberType.User -> LocalColorScheme.current.primary
        MemberType.Contact -> LocalColorScheme.current.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .clip(shape = MaterialTheme.shapes.large)
            .background(color = backgroundColor),
    ) {
        Column(
            modifier = modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    title,
                    color = fontColor,
                    style = LocalTypography
                        .current.labelMedium
                        .copy(fontWeight = FontWeight.SemiBold)
                )
            }
            content()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    time,
                    style = LocalTypography.current.labelSmall,
                    color = dateColor
                )
            }
        }
    }

}

@Preview
@Composable
private fun Preview() {
    Box(modifier = Modifier.padding(40.dp)) {
        ChatBubble(id = "d9_ko-sLpKl3-ld0ck", title = "Jack", "8:31 AM") {
            Text(
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " +
                        "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet." +
                        " Pellentesque et sapien eu neque sodales accumsan id at lorem."
            )
        }
    }
}
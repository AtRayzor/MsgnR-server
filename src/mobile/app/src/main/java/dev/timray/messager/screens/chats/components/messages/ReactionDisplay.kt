package dev.timray.messager.components.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.timray.messager.core.chats.MessageReactionGroup
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.LocalTypography


internal val LocalSurfaceColor = compositionLocalOf { Color.Unspecified }

@Composable
private fun MessageReactionSymbolButton(symbol: String) {
    Box(
        modifier = Modifier
    ) {
        Text(symbol, style = TextStyle(fontSize = 12.sp))
    }
}

@Composable
private fun MessageReactionContainer(
    count: Int,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colorScheme = LocalColorScheme.current
    val typography = LocalTypography.current
    val surfaceColor = LocalSurfaceColor.current

    when (count) {
        1 -> Box(
            modifier = Modifier
                .clip(shape = MaterialTheme.shapes.small)
                .background(color = surfaceColor)
                .padding(2.dp)
                .clickable(onClick = onClick),
        ) { content() }

        else ->
            Row(
                modifier = Modifier
                    .clip(shape = MaterialTheme.shapes.small)
                    .background(color = colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .clickable(onClick = onClick),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box { content() }
                Text(
                    count.toString(),
                    style = typography.labelSmall.copy(color = colorScheme.onSurfaceVariant)
                )
            }
    }
}


@Composable
fun MessageReactionsDisplay(
    onReactionSelected: (MessageReactionGroup) -> Unit,
    reactions: List<MessageReactionGroup>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            reactions.forEach {
                MessageReactionContainer(it.count, onClick = { }) {
                    MessageReactionSymbolButton(
                        symbol = it.symbol
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ContactLightThemePreview() {
    val colorScheme = LocalTheme.current.colorScheme

    CompositionLocalProvider(LocalSurfaceColor provides colorScheme.surfaceContainerHighest) {
        MessageReactionsDisplay(
            reactions = listOf(
                MessageReactionGroup(symbol = "💗", count = 2),
                MessageReactionGroup(symbol = "🤞", count = 5),
            ),
            onReactionSelected = { },
        )
    }
}

// 🤞
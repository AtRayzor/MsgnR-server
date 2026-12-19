package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalTypography
import dev.timray.messager.work.utils.emojis.UnicodeEmoji
import dev.timray.messager.work.utils.emojis.UnicodeEmojiGroup
import dev.timray.messager.work.utils.emojis.UnicodeEmojiSet

@Composable
fun EmojiPicker(
    modifier: Modifier = Modifier,
    onEmojiPicked: (UnicodeEmoji) -> Unit,
    set: UnicodeEmojiSet,
) {
    EmojiPickerCore(
        modifier = modifier,
        groups = set.groups,
        onEmojiPicked = onEmojiPicked,
    )
}

@Composable
private fun EmojiPickerCore(
    modifier: Modifier = Modifier,
    onEmojiPicked: (UnicodeEmoji) -> Unit = {},
    groups: List<UnicodeEmojiGroup>,
) {
    val typography = LocalTypography.current

    Box(modifier = modifier) {
        Box {
            LazyVerticalGrid(
                columns = GridCells.FixedSize(24.dp),
            ) {
                groups.forEach { grp ->
                    item(grp.name, span = { GridItemSpan(maxLineSpan) }) {
                        Row(horizontalArrangement = Arrangement.Center) {
                            Text(
                                grp.name,
                                style = typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    grp.subgroups.forEach { subgroup ->
                        item(subgroup.name, span = { GridItemSpan(maxLineSpan) }) {
                            Text(subgroup.name)
                        }

                        emojiDisplay(subgroup.emojis, onEmojiPicked = onEmojiPicked)

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun LazyGridScope.emojiDisplay(
    emojis: List<UnicodeEmoji>,
    onEmojiPicked: (UnicodeEmoji) -> Unit,
) {
    items(emojis, key = { it.codePoints }) { emojiItem ->
        EmojiButton(emoji = emojiItem.emoji, onClick = { onEmojiPicked(emojiItem) })
    }
}

@Composable
fun EmojiPicker(
    modifier: Modifier = Modifier,
    onEmojiPicked: (UnicodeEmoji) -> Unit = {},
    emojis: List<UnicodeEmoji>,
) {
    Box(modifier = modifier) {
        LazyVerticalGrid(columns = GridCells.Adaptive(24.dp)) {
            items(emojis, key = { it.codePoints }) { emojiItem ->
                EmojiButton(emoji = emojiItem.emoji, onClick = { onEmojiPicked(emojiItem) })
            }
        }
    }
}

@Composable
private fun EmojiButton(
    emoji: String,
    onClick: () -> Unit,
) {
    Box(modifier = Modifier.clickable(onClick = onClick)) {
        Text(emoji)
    }
}

@Preview
@Composable
private fun Preview() {
}

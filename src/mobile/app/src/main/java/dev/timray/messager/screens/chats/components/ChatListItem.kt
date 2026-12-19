package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.ui.theme.LocalTheme

data class ChatListItemContent(
    val id: String,
    val displayName: String,
    val latestMessageText: String?,
    val latestMessageTime: String?,
    val fallbackColor: String,
    val avatarSource: PhotoInfo? = null,
)

@Composable
fun ChatListItem(
    content: ChatListItemContent,
    onClick: () -> Unit = {},
    enabled: Boolean = true,
    selected: Boolean = false,
) {
    val theme = LocalTheme.current
    val colors =
        if (!theme.isDarkTheme) {
            ChatListItemColors(
                surface =
                    if (!selected) {
                        theme.palettes.secondary.l95
                    } else {
                        theme.colorScheme.secondaryContainer
                    },
                title =
                    if (!selected) {
                        theme.colorScheme.onSecondaryFixed
                    } else {
                        theme.colorScheme.primary
                    },
                content =
                    if (!selected) {
                        theme.colorScheme.onSecondaryFixed
                    } else {
                        theme.colorScheme.primary
                    },
            )
        } else {
            ChatListItemColors(
                surface =
                    if (!selected) {
                        theme.colorScheme.surfaceContainer
                    } else {
                        theme.colorScheme.secondaryContainer
                    },
                title =
                    if (!selected) {
                        theme.colorScheme.onSurface
                    } else {
                        theme.colorScheme.onSecondaryContainer
                    },
                content =
                    if (!selected) {
                        theme.colorScheme.onSurfaceVariant
                    } else {
                        theme.colorScheme.onSecondaryFixedVariant
                    },
            )
        }

    Row(
        modifier =
            Modifier
                .clip(shape = theme.shapes.extraLarge)
                .clickable(onClick = onClick)
                .background(color = colors.surface)
                .defaultMinSize(minHeight = 72.dp)
                .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            displayName = content.displayName,
            size = AvatarSize.Medium,
            source = content.avatarSource,
            fallbackColor = Color(content.fallbackColor.toColorInt()),
        )

        Column {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = content.displayName,
                    style = theme.typography.titleMedium.copy(color = colors.title),
                )

                if (content.latestMessageTime != null) {
                    Text(
                        content.latestMessageTime,
                        style = theme.typography.labelSmall.copy(color = colors.content),
                    )
                }
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 20.dp),
                horizontalArrangement =
                    if (content.latestMessageText != null) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.End
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (content.latestMessageText != null) {
                    Text(
                        text = content.latestMessageText,
                        style = theme.typography.bodyMedium.copy(color = colors.content),
                    )
                }
            }
        }
    }
}

private data class ChatListItemColors(
    val surface: Color,
    val title: Color,
    val content: Color,
)

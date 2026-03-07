package dev.timray.messager.components.chats

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.components.common.AvatarPlaceHolder

@Composable
fun ChatListItem(
    displayName: String,
    latestMessageText: String?,
    latestMessageTime: String?,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    val supportingContent: (@Composable () -> Unit)? =
        if (latestMessageText != null)
            ({ Text(latestMessageText) })
        else null
    val trailingContent: (@Composable () -> Unit)? =
        if (latestMessageTime != null)
            ({ Text(latestMessageTime) })
        else null

    ListItem(
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        leadingContent = { AvatarPlaceHolder(displayName = displayName) },
        headlineContent = { Text(displayName) },
        supportingContent = supportingContent,
        trailingContent = trailingContent
    )
}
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
    latestMessageText: String,
    latestMessageTime: String,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    ListItem(
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        leadingContent = { AvatarPlaceHolder(displayName = displayName) },
        headlineContent = { Text(displayName) },
        supportingContent = { Text(latestMessageText) },
        trailingContent = { Text(latestMessageTime) }
    )
}
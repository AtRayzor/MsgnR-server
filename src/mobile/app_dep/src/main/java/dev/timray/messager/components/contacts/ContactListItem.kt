package dev.timray.messager.components.contacts

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.core.PhotoInfo

@Composable
fun ContactListItem(
    name: String,
    email: String,
    onClick: () -> Unit = { },
    trailingContent: @Composable () -> Unit = { },
    avatarSource: PhotoInfo? = null,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Avatar(
                displayName = name,
                source = avatarSource,
                size = AvatarSize.Medium
            )
        },
        headlineContent = { Text(name) },
        supportingContent = { Text(email) },
        trailingContent = trailingContent
    )
}
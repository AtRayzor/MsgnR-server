package dev.timray.messager.screens.chats.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AppBarRow
import androidx.compose.material3.AppBarRowScope
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.timray.messager.work.utils.emojis.LocalWindowSize
import dev.timray.messager.work.utils.emojis.WindowSize

@Composable
fun TopBarActions(content: AppBarRowScope.() -> Unit) {
    val maxCount =
        when (LocalWindowSize.current) {
            WindowSize.Compact -> 2
            WindowSize.Medium -> 3
            WindowSize.Expanded -> 5
        }

    AppBarRow(
        maxItemCount = maxCount,
        overflowIndicator = {
            IconButton(onClick = { it.show() }) {
                Icon(imageVector = Icons.Outlined.MoreVert, contentDescription = null)
            }
        },
        content = content,
    )
}

fun AppBarRowScope.actionItem(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector,
) {
    customItem(
        appbarContent = {
            IconButton(onClick = onClick) {
                Icon(imageVector = icon, contentDescription = null)
            }
        },
        menuContent = {
            DropdownMenuItem(
                text = { Text(text) },
                onClick = onClick,
                leadingIcon = {
                    Icon(imageVector = icon, contentDescription = null)
                },
            )
        },
    )
}

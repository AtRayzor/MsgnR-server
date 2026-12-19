package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.model.getFallbackColor
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.SignOutScreenKey
import dev.timray.messager.navigation.getSharedNavigator

@Composable
fun AccountMenu() {
    // val navigator = LocalNavigator.currentOrThrow
    val userInfo = LocalFullyAuthorizedUserInfo.current
    var isExpanded by remember { mutableStateOf(false) }
    val navigator = getSharedNavigator(AppGroupKey)

    Box {
        Avatar(
            displayName = userInfo.displayName,
            source = userInfo.avatarPhoto,
            onClick = { isExpanded = true },
            fallbackColor = userInfo.getFallbackColor(),
        )
    }

    DropdownMenu(
        expanded = isExpanded,
        offset = DpOffset(x = 0.dp, y = 8.dp),
        onDismissRequest = { isExpanded = false },
    ) {
        AccountMenuListItem(
            text = "Profile",
            icon = Icons.Filled.Person,
            onClick = {
                // TODO: go to settings menu
            },
        )

        AccountMenuListItem(
            text = "Sign out",
            icon = Icons.AutoMirrored.Outlined.Logout,
            onClick = {
                navigator.replaceAllWith(SignOutScreenKey)
            },
        )
    }
}

@Composable
private fun AccountMenuListItem(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector,
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
        },
    )
}

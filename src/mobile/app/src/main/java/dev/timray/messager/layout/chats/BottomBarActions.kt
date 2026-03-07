package dev.timray.messager.layout.chats

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.LocalUserInfo
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.destinations.NavDestination

@Composable
fun RowScope.BottomBarActions() {
    val navigator = LocalNavigator.currentOrThrow
    val destination = LocalNavLocation.currentOrThrow.destination as NavDestination
    val isChatDestination =
        destination is AppNavDestination.ChatList || destination is AppNavDestination.ActiveChat
    val userResourceId = LocalUserInfo.currentOrThrow.resourceId

    NavigationBarItem(
        onClick = {
            if (!isChatDestination) {
                navigator.navigate {
                    updateStack(AppBackStackKey) {
                        push(AppNavDestination.ChatList(userResourceId))
                    }
                }
            }
        },
        label = { Text("Chats") },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "chats"
            )
        },
        selected = isChatDestination
    )
}

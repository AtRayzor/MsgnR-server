package dev.timray.messager.layout.chats

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination

@Composable
fun AppFab() {
    val navigator = LocalNavigator.currentOrThrow

    SmallFloatingActionButton(
        onClick = {
            navigator.navigate {
                updateStack(AppBackStackKey) {
                    push(AppNavDestination.NewChat)
                }
            }
        }
    ) {
        Icon(imageVector = Icons.Outlined.Edit, contentDescription = "start new chat")
    }
}

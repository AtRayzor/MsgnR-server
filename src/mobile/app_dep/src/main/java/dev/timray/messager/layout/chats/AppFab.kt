package dev.timray.messager.layout.chats

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.keys.ChatNavDestinationKey

@Composable
fun AppFab() {
    val navigator = LocalNavigator.currentOrThrow

    FloatingActionButton(
        shape = CircleShape,
        onClick = {
            navigator.navigate {
                updateStack {
                   it.push (ChatNavDestinationKey.NewChat)
                }
            }
        }
    ) {
        Icon(imageVector = Icons.Outlined.Edit, contentDescription = "start new chat")
    }
}

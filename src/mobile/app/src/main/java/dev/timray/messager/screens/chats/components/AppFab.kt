package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.getSharedNavigator

@Composable
fun AppFab() {
    val navigator = getSharedNavigator(ChatsGroupKey)

    FloatingActionButton(
        shape = CircleShape,
        onClick = {
            navigator.navigate(ChatScreensKey.NewChat)
        },
    ) {
        Icon(imageVector = Icons.Outlined.Edit, contentDescription = "start new chat")
    }
}

package dev.timray.messager.screens.chats

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.destinations.AppNavDestination

@Composable
fun AppContentTitle() {
    when (val destination = LocalNavLocation.currentOrThrow.destination as? AppNavDestination) {
        is AppNavDestination.ActiveChat -> ActiveChatTitle(destination)
        AppNavDestination.Menu -> Text("Menu")
        AppNavDestination.NewChat -> Text("New Chat")
        AppNavDestination.NewGroupChat -> Text("New Group Chat")
        else -> {}
    }
}
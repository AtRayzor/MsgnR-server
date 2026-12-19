package dev.timray.messager.screens.chats

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.ChatNavDestinationKey

@Composable
fun AppContentTitle() {
    when (val destination = LocalNavLocation.currentOrThrow.destinationKey) {
        is ChatNavDestinationKey.ActiveChat -> Text("")
        ChatNavDestinationKey.Menu -> Text("Menu")
        ChatNavDestinationKey.NewChat -> Text("New Chat")
        ChatNavDestinationKey.NewGroupChat -> Text("New Group Chat")
        AddressBookNavDestinationKey.ContactsSearch -> Text("Contacts Search")
        else -> {}
    }
}
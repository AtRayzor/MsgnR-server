package dev.timray.messager.screens.chats

import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.screens.ScreenView

class CreateNewChatView : ScreenView<ChatsGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
        entry<ChatScreensKey.CreateChat> { key ->
        }
    }
}

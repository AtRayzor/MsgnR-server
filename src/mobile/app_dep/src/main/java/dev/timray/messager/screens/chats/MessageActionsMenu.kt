package dev.timray.messager.screens.chats

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.messages.MessageActionsMenu
import dev.timray.messager.model.chats.ActiveChatViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.MessageActionsMenuKey>.content() {
    layout { content -> content() }

    entry {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory> { factory ->
            factory.create(key.activeChatKey)
        }

        MessageActionsMenu(
            id = key.messageId,
            onItemClicked = {
                viewModel.setReplyTarget(key.messageId)
                navigator.navigate { updateStack { it.dropLast() } }
            }
        )
    }
}

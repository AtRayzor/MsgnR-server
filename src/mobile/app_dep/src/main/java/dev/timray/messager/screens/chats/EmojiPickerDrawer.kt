package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.AppSearchBar
import dev.timray.messager.components.chats.EmojiPicker
import dev.timray.messager.model.chats.ActiveChatViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.utils.emojis.UnicodeEmoji

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.EmojiSelectorDrawer>.content() {
    layout { content -> content() }

    entry {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory> { factory ->
            factory.create(key.activeChatKey)
        }
        val set = viewModel.emojiSet
        var query by remember { mutableStateOf("") }
        var searchResponse by remember { mutableStateOf(emptyList<UnicodeEmoji>()) }

        if (set != null) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppSearchBar(
                    query = query,
                    onQueryChange = {
                        query = it
                        searchResponse =
                            if (it.isNotEmpty()) viewModel.emojiSearch(query)
                            else emptyList()
                    },
                    onSearch = { searchResponse = viewModel.emojiSearch(query) }
                )

                if (query.isEmpty()) {
                    EmojiPicker(
                        set = set,
                        onEmojiPicked = { emojiItem ->
                            viewModel.appendToMessageText(emojiItem.emoji)
                            navigator.navigate { updateStack { it.dropLast() } }
                        })
                } else {
                    if (searchResponse.isNotEmpty()) {
                        EmojiPicker(emojis = searchResponse, onEmojiPicked = { })
                    } else {

                    }
                }
            }
        }
    }
}
package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.chats.ChatListItem
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination

@Composable
fun ChatList() {
    val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
        factory.create()
    }
    val state by viewModel.state.collectAsState()
    val navigator = LocalNavigator.currentOrThrow

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        if (state.activeChats.isNotEmpty()) {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(state.activeChats, { it.id }) { chat ->
                    ChatListItem(
                        displayName = chat.groupName ?: chat.latestMessage?.senderName ?: "",
                        latestMessageText = chat.latestMessage?.text,
                        latestMessageTime = chat.latestMessage?.sentAt,
                        onClick = {
                            navigator.navigate {
                                updateStack(AppBackStackKey) {
                                    push(
                                        AppNavDestination.ActiveChat(
                                            id = chat.id
                                        )
                                    )
                                }
                            }
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text("No chats were found.")
            }
        }
    }
}
package dev.timray.messager.screens.chats

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.localNavigator
import dev.timray.messager.components.chats.ChatInput
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.layout.AppLayout
import dev.timray.messager.layout.AppModalContentLayout
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.chatScreens() {

    entry<AppNavDestination.ChatList> { key ->
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create(key)
        }
        val state by viewModel.state.collectAsState()
        val navigator = localNavigator.currentOrThrow

        AppLayout(floatingActionButton = {
            SmallFloatingActionButton(
                onClick = {
                    navigator.navigate {
                        updateStack(AppBackStackKey) { push(AppNavDestination.NewChat) }
                    }
                }
            ) {
                Icon(imageVector = Icons.Outlined.Edit, contentDescription = "start new chat")
            }
        }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                if (state.activeChats.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(state.activeChats, { it.id }) { chat ->
                            ListItem(
                                modifier = Modifier.clickable(
                                    enabled = true,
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
                                ),
                                headlineContent = {
                                    if (chat.groupName != null) {
                                        Text(chat.groupName)
                                    }
                                },
                                supportingContent = {
                                    Text(chat.latestMessage.text)
                                },
                                trailingContent = {
                                    Text(chat.latestMessage.sentAt)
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
    }

    entry<AppNavDestination.ActiveChat> { key ->
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val state by viewModel.state.collectAsState()
        val navigator = localNavigator.currentOrThrow

        AppModalContentLayout(title = { Text("Chat") }, onBackArrowClick = {
            navigator.navigate {
                updateStack(AppBackStackKey) { pop() }
            }
        }) {
            Column() {
                LazyColumn() {
                    items(items = state.messages, key = { it.id }) { message ->
                        ListItem(
                            leadingContent = { AvatarPlaceHolder(displayName = message.senderName!!) },
                            headlineContent = { Text(message.text) },
                            trailingContent = {
                                Text(message.sentAt)
                            }
                        )
                    }
                }
                ChatInput(
                    value = state.inputMessageText,
                    onValueChange = { viewModel.updateMessageText(it) },
                    onDone = { viewModel.sendNewMessage() }
                )
            }
        }
    }


    entry<AppNavDestination.NewChat> {
        val viewModel = hiltViewModel<AppScreensViewModel>()
        val state by viewModel.state.collectAsState()
        val navigator = localNavigator.currentOrThrow

        AppModalContentLayout(
            title = { Text("New Chat") },
            onBackArrowClick = {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            }
        )
        {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = state.contacts, key = { it.id }) { contact ->
                    ListItem(
                        modifier = Modifier.clickable(
                            enabled = true,
                            onClick = { viewModel.addNewChat(targetId = contact.id) }
                        ),
                        leadingContent = {
                            AvatarPlaceHolder(
                                displayName = contact.name,
                                size = 28.dp
                            )
                        },
                        headlineContent = { Text(contact.name) },
                        supportingContent = { Text(contact.email) },
                    )
                }
            }
        }
    }


    entry<AppNavDestination.Menu> {
        val navigator = localNavigator.currentOrThrow
        val viewModel = hiltViewModel<AppScreensViewModel>()

        AppModalContentLayout(
            title = { Text("Menu") },
            onBackArrowClick = {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    ListItem(
                        modifier = Modifier
                            .clickable(enabled = true, onClick = { viewModel.requestSignOut() }),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "sign out"
                            )
                        },
                        headlineContent = { Text("Sign out") },
                    )
                }
            }
        }
    }

}
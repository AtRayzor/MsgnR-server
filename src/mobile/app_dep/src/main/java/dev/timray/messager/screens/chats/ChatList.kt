package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.chats.ChatListItem
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.layout.TopBarActions
import dev.timray.messager.layout.actionItem
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.AppFab
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.ChatList>.content() {
    layout { content ->
        val navigator = LocalNavigator.currentOrThrow
        val theme = LocalTheme.current
        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    "MessageR",
                    actions = {
                        TopBarActions {
                            actionItem(
                                text = "Send photo",
                                onClick = {},
                                icon = Icons.Outlined.PhotoCamera,
                            )

                            actionItem(
                                text = "New group",
                                onClick = {
                                    navigator.navigate {
                                        updateStack {
                                            it.push(
                                                ChatNavDestinationKey.NewGroupChat,
                                            )
                                        }
                                    }
                                },
                                icon = Icons.Outlined.People,
                            )

                            actionItem(
                                text = "Settings",
                                onClick = {
                                    navigator.navigate {
                                        updateStack {
                                            it.push(
                                                SettingsNavDestinationKey.Settings,
                                            )
                                        }
                                    }
                                },
                                icon = Icons.Outlined.Settings,
                            )
                        }
                    },
                )
            },
            floatingActionButton = { AppFab() },
            content = content,
        )
    }

    entry {
        val viewModel =
            hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
                factory.create()
            }
        val state by viewModel.state.collectAsState()
        val navigator = LocalNavigator.currentOrThrow

        Column(
            modifier =
                Modifier
                    .fillMaxWidth(),
        ) {
            if (state.activeChats.isNotEmpty()) {
                LazyColumn(
                    modifier =
                        Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(state.activeChats, { it.id }) { chat ->
                        val displayName =
                            chat.group.name
                                ?: if (chat.members.size == 1) {
                                    chat.members[0].displayName ?: ""
                                } else {
                                    ""
                                }
                        val avatarSource =
                            if (chat.members.size == 1) {
                                val otherMemberAvatar = chat.members[0].avatarPhoto
                                if (otherMemberAvatar != null) {
                                    PhotoInfo(
                                        src = otherMemberAvatar.url,
                                        altText = otherMemberAvatar.altText,
                                    )
                                } else {
                                    null
                                }
                            } else {
                                null
                            }

                        ChatListItem(
                            displayName = displayName,
                            latestMessageText = chat.latestMessage?.text,
                            latestMessageTime = chat.latestMessage?.sentAt,
                            avatarSource = avatarSource,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(
                                            ChatNavDestinationKey.ActiveChat(
                                                id = chat.id,
                                                groupName = chat.group.name,
                                                groupId = chat.group.id,
                                            ),
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            } else {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                ) {
                    Text("No chats were found.")
                }
            }
        }
    }
}

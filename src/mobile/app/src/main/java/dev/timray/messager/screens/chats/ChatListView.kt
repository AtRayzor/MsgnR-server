package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.layout.FabLayout
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.getLocalNavigatorFor
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.AppFab
import dev.timray.messager.screens.chats.components.ChatListItem
import dev.timray.messager.screens.chats.components.TopAppBar
import dev.timray.messager.screens.chats.components.TopBarActions
import dev.timray.messager.screens.chats.components.actionItem
import dev.timray.messager.screens.chats.layout.ChatScreensLayout
import dev.timray.messager.screens.chats.model.ChatListViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<ChatsGroupKey>>())
class ChatsListView : ScreenView<ChatsGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
        entry(ChatScreensKey.ChatListScreenKey) { key ->
            val viewModel = localViewModel<ChatsGroupKey, ChatListViewModel>(key)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val navigator = getLocalNavigatorFor(key)
            val userInfo = LocalFullyAuthorizedUserInfo.current

            ChatsListViewLayout {
                Column(
                    modifier =
                        Modifier
                            .padding(top = 16.dp)
                            .fillMaxWidth(),
                ) {
                    if (state.chatList.isNotEmpty()) {
                        LazyColumn(
                            modifier =
                                Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(state.chatList, { it.id }) { chat ->
                                ChatListItem(
                                    content = chat,
                                    onClick = {
                                        navigator.navigate(ChatScreensKey.ActiveChat(chat.id))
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
    }
}

@Composable
private fun ChatsListViewLayout(content: @Composable () -> Unit) {
    val navigator = getSharedNavigator()

    ChatScreensLayout(
        topBar = {
            TopAppBar(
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
                                navigator.navigate(ChatScreensKey.NewChat)
                                // TODO: navigate to NewGroupChat
                            },
                            icon = Icons.Outlined.People,
                        )

                        actionItem(
                            text = "Settings",
                            onClick = {
                                // TODO: open settings menu
                            },
                            icon = Icons.Outlined.Settings,
                        )
                    }
                },
            )
        },
    ) {
        FabLayout(floatingActionButton = { AppFab() }) { content() }
    }
}

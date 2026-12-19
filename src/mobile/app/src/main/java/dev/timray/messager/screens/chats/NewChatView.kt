package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.components.contacts.ContactScreenSearchBar
import dev.timray.messager.layout.FabLayout
import dev.timray.messager.layout.FabLayoutDefaults
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.getLocalNavigatorFor
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.ActionIconButton
import dev.timray.messager.screens.chats.components.AddContactsFloatingActionButton
import dev.timray.messager.screens.chats.components.TopAppBar
import dev.timray.messager.screens.chats.layout.ChatScreensLayout
import dev.timray.messager.screens.chats.model.NewChatAsyncActions
import dev.timray.messager.screens.chats.model.NewChatIntent
import dev.timray.messager.screens.chats.model.NewChatViewModel
import dev.timray.messager.ui.theme.LocalTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(
    AppScope::class,
    binding = binding<ScreenView<ChatsGroupKey>>(),
)
class NewChatView : ScreenView<ChatsGroupKey> {
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
            entry<ChatScreensKey.NewChat> { key ->
                val theme = LocalTheme.current
                val typography = theme.typography
                val colorScheme = theme.colorScheme
                val viewModel =
                    localViewModel<ChatsGroupKey, NewChatViewModel>(key)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val contacts = state.contacts
                val mainNavigator = getSharedNavigator(AppGroupKey)
                val navigator = getLocalNavigatorFor(key)

                NewChatLayout(
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = { q ->
                        viewModel.handle(NewChatIntent.SetSearchQuery(q))
                    },
                ) {
                    if (contacts.isNotEmpty()) {
                        FabLayout(
                            fabPadding =
                                PaddingValues(
                                    top = 32.dp,
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 8.dp,
                                ),
                            floatingActionButton = {
                                AddContactsFloatingActionButton(onClick = {
                                    mainNavigator.navigate(
                                        AddressBookScreensKey.contactsSearchScreen(),
                                    )
                                })
                            },
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item(key = "contactListHeader") {
                                    Text(
                                        "Select Contact",
                                        modifier = Modifier.padding(start = 16.dp),
                                        style =
                                            typography.headlineSmall.copy(
                                                color = colorScheme.onSurfaceVariant,
                                            ),
                                    )
                                }

                                items(
                                    items = contacts,
                                    key = { it.id },
                                ) { contact ->
                                    ListItem(
                                        leadingContent = {
                                            AvatarPlaceHolder(
                                                displayName = contact.displayName,
                                                size = AvatarSize.Medium,
                                                fallbackColor =
                                                    Color(
                                                        contact.fallbackColor.toColorInt(),
                                                    ),
                                            )
                                        },
                                        trailingContent = {
                                            IconButton(onClick = {
                                                viewModel.handle(
                                                    NewChatIntent.AddNewChatFromRemote(contact),
                                                )
                                            }) {
                                                Icon(
                                                    imageVector =
                                                        Icons.AutoMirrored.Outlined.Message,
                                                    contentDescription = null,
                                                    tint = colorScheme.primary,
                                                )
                                            }
                                        },
                                        headlineContent = {
                                            Text(
                                                contact.displayName,
                                            )
                                        },
                                        supportingContent = { Text(contact.email) },
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier =
                                Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        "You do not have any contacts.",
                                        style = typography.headlineLarge,
                                    )
                                    TextButton(onClick = {
                                        mainNavigator.navigate(
                                            AddressBookScreensKey.contactsSearchScreen(),
                                        )
                                    }) {
                                        Text("Find Contacts")
                                    }
                                }
                            }
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.actionsFlow.collect { action ->
                        when (action) {
                            is NewChatAsyncActions.GoToChatScreen -> {
                                navigator.navigate(
                                    ChatScreensKey.ActiveChat(action.chatId),
                                )
                            }
                        }
                    }
                }
            }
        }
}

@Composable
private fun NewChatLayout(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    val navigator = getSharedNavigator()
    val appNavigator = getSharedNavigator(AppGroupKey)

    ChatScreensLayout(
        topBar = {
            TopAppBar(
                title = "New chat",
                enableBack = true,
                search = {
                    ContactScreenSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                    )
                },
                actions = {
                    ActionIconButton(icon = Icons.Outlined.PersonAdd, onClick = {
                        appNavigator.navigate(AddressBookScreensKey.contactsSearchScreen())
                    })

                    ActionIconButton(icon = Icons.Filled.Group, onClick = {
                        navigator.navigate(ChatScreensKey.NewGroupChat)
                    })
                },
            )
        },
        content = content,
    )
}

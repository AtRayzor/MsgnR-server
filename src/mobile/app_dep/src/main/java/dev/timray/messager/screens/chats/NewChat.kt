package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.ActionIconButton
import dev.timray.messager.components.AppSearchBar
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.components.contacts.AddContactsFloatingActionButton
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.NewChat>.content() {
    layout { content ->
        val navigator = LocalNavigator.currentOrThrow

        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val state by viewModel.state.collectAsState()

        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    title = "New chat",
                    onBack = { navigator.navigate { updateStack { it.dropLast() } } },
                    search = {
                        if (!state.contacts.isEmpty()) {
                            AppSearchBar(
                                modifier = Modifier.sizeIn(maxWidth = 520.dp),
                                query = "",
                                onQueryChange = {}
                            )
                        }
                    },
                    actions = {
                        ActionIconButton(icon = Icons.Outlined.PersonAdd, onClick = {
                            navigator.navigate { updateStack { it.push(AddressBookNavDestinationKey.ContactsSearch) } }
                        })

                        ActionIconButton(icon = Icons.Filled.Group, onClick = {
                            navigator.navigate { updateStack { it.push(ChatNavDestinationKey.NewGroupChat) } }
                        })
                    }
                )
            },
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
        val typography = LocalTypography.current
        val colorScheme = LocalColorScheme.current

        Spacer(modifier = Modifier.padding(16.dp))

        if (!state.contacts.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "contactListHeader") {
                    Text(
                        "Select Contact",
                        modifier = Modifier.padding(start = 16.dp),
                        style = typography.headlineSmall.copy(
                            color = colorScheme.onSurfaceVariant,
                        )
                    )
                }

                items(items = state.contacts, key = { it.id }) { contact ->
                    ListItem(
                        modifier = Modifier.clickable(
                            enabled = true,
                            onClick = { viewModel.addNewChat(targetId = contact.id) }
                        ),
                        leadingContent = {
                            AvatarPlaceHolder(
                                displayName = contact.displayName,
                                size = AvatarSize.Medium
                            )
                        },
                        headlineContent = { Text(contact.displayName) },
                        supportingContent = { Text(contact.email) },
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxWidth(),
                    floatingActionButton = {
                        AddContactsFloatingActionButton(onClick = {
                            navigator.navigate { updateStack { it.push(AddressBookNavDestinationKey.ContactsSearch) } }
                        })
                    },
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(paddingValues),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("You do not have any contacts.", style = typography.headlineLarge)
                    }
                }
            }
        }
    }
}
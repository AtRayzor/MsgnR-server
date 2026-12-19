package dev.timray.messager.screens.contacts

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.R
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.ActionIconButton
import dev.timray.messager.components.AppSearchBar
import dev.timray.messager.components.contacts.AddContactsFloatingActionButton
import dev.timray.messager.components.contacts.ContactListItem
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun NavDestinationEntryProviderScope<AppNavEntryGroup.AddressBookNavEntryGroup, AddressBookNavDestinationKey.ContactsViewDestination>.content() {
    layout { content ->

        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val state by viewModel.state.collectAsStateWithLifecycle()

        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    title = "Contacts",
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
                        ActionIconButton(icon = Icons.Filled.PersonAdd, onClick = {
                            navigator.navigate {
                                updateStack {
                                    it.push(
                                        AddressBookNavDestinationKey.ContactsSearch
                                    )
                                }
                            }
                        })
                        ActionIconButton(
                            icon = Icons.AutoMirrored.Filled.Chat,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(
                                            ChatNavDestinationKey.NewGroupChat
                                        )
                                    }
                                }
                            }
                        )
                    }
                )
            },
            content = content,
        )
    }

    entry {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val state by viewModel.state.collectAsStateWithLifecycle()

        if (!state.contacts.isEmpty()) {
            LazyColumn() {
                items(items = state.contacts, key = { it.id }) { contact ->
                    ContactListItem(
                        name = contact.displayName,
                        email = contact.email,
                        onClick = { },
                        trailingContent = {
                            IconButton(
                                onClick = { viewModel.removeContact(contact.id) }
                            ) {

                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "add contact"
                                )
                            }
                        }
                    )
                }
            }
        } else {
            Box() {
                Scaffold(
                    floatingActionButton = {
                        AddContactsFloatingActionButton(
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(
                                            AddressBookNavDestinationKey.ContactsViewDestination
                                        )
                                    }
                                }
                            }
                        )
                    }
                ) {
                    Column() {
                        Image(
                            painter = painterResource(R.drawable.emptycontactsillustration),
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}
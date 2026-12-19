package dev.timray.messager.screens.contacts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.contacts.ContactListItem
import dev.timray.messager.components.contacts.ContactScreenSearchBar
import dev.timray.messager.navigation.AddressBookGroupKey
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.TopAppBar
import dev.timray.messager.screens.chats.layout.ChatScreensLayout
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AddressBookGroupKey>>())
class ContactsSearchView : ScreenView<AddressBookGroupKey> {
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<AddressBookGroupKey>>.() -> Unit = {
            entry<AddressBookScreensKey.ContactSearch> { key ->
                val viewModel = localViewModel<AddressBookGroupKey, ContactSearchViewModel>(key)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val errorMessage = state.errorMessage

                ContactsSearchViewLayout(
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = { query ->
                        viewModel.handle(ContactSearchIntent.QueryChange(query))
                    },
                ) {
                    Column {
                        if (errorMessage == null) {
                            LazyColumn {
                                items(items = state.searchResults, key = { it.id }) { contact ->
                                    ContactListItem(
                                        name = contact.displayName,
                                        email = contact.email,
                                        trailingContent = {
                                            if (!state.activeContactIds.contains(contact.id)) {
                                                IconButton(
                                                    onClick = {
                                                        viewModel.handle(
                                                            ContactSearchIntent.AddContact(
                                                                contact.id,
                                                            ),
                                                        )
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Add,
                                                        contentDescription = "add contact",
                                                    )
                                                }
                                            } else {
                                                IconButton(
                                                    onClick = {
                                                        viewModel.handle(
                                                            ContactSearchIntent.RemoveContact(
                                                                contact.id,
                                                            ),
                                                        )
                                                    },
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Delete,
                                                        contentDescription = "add contact",
                                                    )
                                                }
                                            }
                                        },
                                        fallbackColor = Color(contact.fallbackColor.toColorInt()),
                                    )
                                }
                            }
                        } else {
                            Text(errorMessage)
                        }
                    }
                }
            }
        }
}

@Composable
fun ContactsSearchViewLayout(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    ChatScreensLayout(
        topBar = {
            TopAppBar(title = "Find Users", enableBack = true, search = {
                ContactScreenSearchBar(query = searchQuery, onQueryChange = onSearchQueryChange)
            })
        },
        content = content,
    )
}

package dev.timray.messager.screens.contacts

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.contacts.ContactListItem
import dev.timray.messager.navigation.AddressBookGroupKey
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.ActionIconButton
import dev.timray.messager.screens.chats.components.AddContactsFloatingActionButton
import dev.timray.messager.screens.chats.components.AppSearchBar
import dev.timray.messager.screens.chats.components.TopAppBar
import dev.timray.messager.screens.chats.layout.ChatScreensLayout
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AddressBookGroupKey>>())
class ContactsView : ScreenView<AddressBookGroupKey> {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<AddressBookGroupKey>>.() -> Unit = {
            entry<AddressBookScreensKey.Contacts> { key ->
                val viewModel = sharedViewModel<AddressBookNavGroupViewModel>(AddressBookGroupKey)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val navigator = getSharedNavigator()

                ContactsViewLayout(contacts = state.contacts) {
                    if (state.contacts.isNotEmpty()) {
                        LazyColumn {
                            items(items = state.contacts, key = { it.id }) { contact ->
                                ContactListItem(
                                    name = contact.displayName,
                                    email = contact.email,
                                    onClick = { },
                                    trailingContent = {
                                        IconButton(
                                            onClick = {
                                                // TODO: remove contact
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "add contact",
                                            )
                                        }
                                    },
                                    fallbackColor = Color(contact.fallbackColor.toColorInt()),
                                )
                            }
                        }
                    } else {
                        Box {
                            Scaffold(
                                floatingActionButton = {
                                    AddContactsFloatingActionButton(
                                        onClick = {
                                            navigator.popToIfFound(AddressBookScreensKey.Contacts)
                                        },
                                    )
                                },
                            ) {

                        /*Column {
                            Image(
                                painter = painterResource(R.drawable.emptycontactsillustration),
                                contentDescription = null,
                            )
                        }*/
                            }
                        }
                    }
                }
            }
        }
}

@Composable
fun ContactsViewLayout(
    contacts: List<LocalContactQueryDto>,
    content: @Composable () -> Unit,
) {
    val navigator = getSharedNavigator()

    ChatScreensLayout(
        topBar = {
            TopAppBar(
                title = "Contacts",
                enableBack = true,
                search = {
                    if (contacts.isEmpty()) {
                        AppSearchBar(
                            modifier = Modifier.sizeIn(maxWidth = 520.dp),
                            query = "",
                            onQueryChange = {},
                        )
                    }
                },
                actions = {
                    ActionIconButton(icon = Icons.Filled.Search, onClick = {
                        navigator.navigate(AddressBookScreensKey.ContactSearch)
                    })
                    ActionIconButton(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        onClick = {
                            // TODO: navigate to new group chat
                            // navigator.navigate()
                        },
                    )
                },
            )
        },
        content = content,
    )
}

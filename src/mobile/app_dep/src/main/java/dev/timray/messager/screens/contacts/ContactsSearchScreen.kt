package dev.timray.messager.screens.contacts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.contacts.ContactListItem
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.contacts.ContactsSearchViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

fun NavDestinationEntryProviderScope<AppNavEntryGroup.AddressBookNavEntryGroup, AddressBookNavDestinationKey.ContactsSearch>.content() {
    layout { content ->
        val navigator = LocalNavigator.currentOrThrow

        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    title = "Find contacts",
                    onBack = { navigator.navigate { updateStack { it.dropLast() } } },
                    actions = {},
                )
            },
            content = content,
        )
    }

    entry {
        val viewModel =
            hiltViewModel<ContactsSearchViewModel, ContactsSearchViewModel.Factory> { factory ->
                factory.create()
            }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val errorMessage = state.errorMessage

        Column {
            ContactScreenSearchBar(
                query = state.searchQuery,
                queryType = state.queryType,
                onQueryChange = { viewModel.updateQuery(it) },
                onQueryTypeChange = { viewModel.updateQueryType(it) },
                onSearch = { viewModel.submitSearchQuery() },
            )

            if (errorMessage == null) {
                LazyColumn() {
                    items(items = state.searchResults, key = { it.id }) { contact ->
                        ContactListItem(
                            name = contact.displayName,
                            email = contact.email,
                            trailingContent = {


                                if (!state.activeContactIds.contains(contact.id)) {
                                    IconButton(
                                        onClick = { viewModel.addContact(contact.id) }
                                    ) {

                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "add contact"
                                        )
                                    }
                                } else {

                                    IconButton(
                                        onClick = { viewModel.removeContact(contact.id) }
                                    ) {

                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "add contact"
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                Text(errorMessage)
            }

        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactScreenSearchBar(
    query: String,
    queryType: String,
    onQueryChange: (String) -> Unit,
    onQueryTypeChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    val colorScheme = LocalColorScheme.current
    val typography = LocalTypography.current
    var menuOpen by remember { mutableStateOf(false) }

    SearchBar(
        modifier = Modifier.padding(16.dp),
        expanded = false,
        onExpandedChange = { },
        inputField = {
            SearchBarDefaults
                .InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = { onSearch() },
                    onExpandedChange = { },
                    expanded = true,
                    trailingIcon = {
                        TextButton(
                            modifier = Modifier.fillMaxHeight(),
                            onClick = { menuOpen = true },
                            shape = RoundedCornerShape(topEnd = 900.dp, bottomEnd = 900.dp)
                        ) {
                            Text(
                                queryType,
                            )

                            Box {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowDropDown,
                                    contentDescription = null,
                                    tint = colorScheme.primary
                                )
                                DropdownMenu(
                                    expanded = menuOpen,
                                    onDismissRequest = { menuOpen = false }
                                ) {
                                    listOf("Email", "Name", "Phone").forEach {
                                        DropdownMenuItem(
                                            text = { Text(it) },
                                            onClick = {
                                                onQueryTypeChange(it)
                                                menuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
        }
    ) {}
}
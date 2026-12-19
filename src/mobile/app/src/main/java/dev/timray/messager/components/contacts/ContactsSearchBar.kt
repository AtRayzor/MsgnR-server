package dev.timray.messager.components.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.core.contacts.Contact
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.ui.theme.LocalTheme

data class ContactsSearchState(
    val searchQuery: String = "",
    val queryTypes: List<String> = emptyList(),
    val searchResults: List<Contact> = listOf(),
    val errorMessage: String? = null,
    val updateCount: Int = 0,
    val activeContactIds: List<String> = listOf(),
)

@Composable
fun ContactsSearch(
    state: ContactsSearchState,
    queryChange: (String) -> Unit,
    queryTypeChange: ((String) -> Unit)? = null,
    onSearch: () -> Unit = { },
    onAddContact: (String) -> Unit = { },
    onRemoveContact: (String) -> Unit = {},
) {
    val errorMessage = state.errorMessage
    ContactScreenSearchBar(
        query = state.searchQuery,
        onQueryChange = queryChange,
        onQueryTypeChange = queryTypeChange,
        onSearch = onSearch,
        onExpandedChange = {},
        expanded = state.searchQuery.isNotEmpty(),
    ) {
        if (errorMessage == null) {
            LazyColumn {
                items(items = state.searchResults, key = { it.id }) { contact ->
                    ContactListItem(
                        name = contact.displayName,
                        email = contact.email,
                        trailingContent = {
                            if (!state.activeContactIds.contains(contact.id)) {
                                IconButton(
                                    onClick = { onAddContact(contact.id) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "add contact",
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { onRemoveContact(contact.id) },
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

@Composable
fun ContactListItem(
    name: String,
    email: String,
    fallbackColor: Color,
    onClick: () -> Unit = { },
    trailingContent: @Composable () -> Unit = { },
    avatarSource: PhotoInfo? = null,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Avatar(
                displayName = name,
                fallbackColor = fallbackColor,
                source = avatarSource,
                size = AvatarSize.Medium,
            )
        },
        headlineContent = { Text(name) },
        supportingContent = { Text(email) },
        trailingContent = trailingContent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreenSearchBar(
    query: String,
    queryType: String? = null,
    onQueryChange: (String) -> Unit,
    onQueryTypeChange: ((String) -> Unit)? = null,
    onSearch: () -> Unit = { },
    onExpandedChange: (Boolean) -> Unit = { },
    expanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit = { },
) {
    val theme = LocalTheme.current
    val colorScheme = theme.colorScheme
    val primaryPalette = theme.palettes.primary
    var menuOpen by remember { mutableStateOf(false) }

    SearchBar(
        expanded = expanded,
        onExpandedChange = { },
        inputField = {
            SearchBarDefaults
                .InputField(
                    modifier = Modifier.height(52.dp),
                    query = query,
                    onQueryChange = { q -> onQueryChange(q) },
                    onSearch = { onSearch() },
                    onExpandedChange = onExpandedChange,
                    expanded = true,
                    colors =
                        SearchBarDefaults.inputFieldColors(
                            focusedContainerColor = primaryPalette.l98,
                            unfocusedContainerColor = primaryPalette.l90,
                        ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = colorScheme.primary,
                        )
                    },
                    trailingIcon =
                        if (onQueryTypeChange != null && queryType != null) {
                            (
                                {
                                    TextButton(
                                        modifier = Modifier.fillMaxHeight(),
                                        onClick = { menuOpen = true },
                                        shape =
                                            RoundedCornerShape(
                                                topEnd = 900.dp,
                                                bottomEnd = 900.dp,
                                            ),
                                    ) {
                                        Text(
                                            queryType,
                                        )

                                        Box {
                                            Icon(
                                                imageVector = Icons.Outlined.ArrowDropDown,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                            )
                                            DropdownMenu(
                                                expanded = menuOpen,
                                                onDismissRequest = { menuOpen = false },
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
                        } else {
                            null
                        },
                )
        },
    ) {
        content()
    }
}

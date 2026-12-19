package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.layout.SecondaryContentLayout
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey


fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.Menu>.content() {
    layout {content ->
        val navigator = LocalNavigator.currentOrThrow

        SecondaryContentLayout(
            title = "Menu",
            onBackArrowClick = { navigator.navigate { updateStack { it.dropLast() } } },
            content = content
        )
    }

    entry {
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val navigator = LocalNavigator.currentOrThrow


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

                ListItem(
                    modifier = Modifier
                        .clickable(enabled = true, onClick = {
                            navigator.navigate {
                                updateStack {
                                    it.push(AddressBookNavDestinationKey.ContactsViewDestination)
                                }
                            }
                        }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = "contacts"
                        )
                    },
                    headlineContent = { Text("Contacts") },
                )

                ListItem(
                    modifier = Modifier
                        .clickable(
                            enabled = true,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(SettingsNavDestinationKey.Profile)
                                    }
                                }
                            }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "profile"
                        )
                    },
                    headlineContent = { Text("Profile") },
                )
            }
        }
    }
}
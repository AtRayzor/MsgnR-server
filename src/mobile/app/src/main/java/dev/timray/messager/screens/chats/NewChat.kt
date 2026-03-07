package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination

@Composable
fun NewChat() {
    val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
        factory.create()
    }
    val state by viewModel.state.collectAsState()
    val navigator = LocalNavigator.currentOrThrow

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {

        item(key = "groupChat") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ListItem(
                    modifier = Modifier.clickable(enabled = true, onClick = {
                        navigator.navigate {
                            updateStack(AppBackStackKey) {
                                push(AppNavDestination.NewGroupChat)
                            }
                        }
                    }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Chat,
                            contentDescription = "chat icon"
                        )
                    },
                    headlineContent = { Text("New group chat") }
                )
            }
        }

        item(key = "divider") {
            HorizontalDivider()
        }

        items(items = state.contacts, key = { it.id }) { contact ->
            ListItem(
                modifier = Modifier.clickable(
                    enabled = true,
                    onClick = { viewModel.addNewChat(targetId = contact.id) }
                ),
                leadingContent = {
                    AvatarPlaceHolder(
                        displayName = contact.name,
                        size = AvatarSize.Medium
                    )
                },
                headlineContent = { Text(contact.name) },
                supportingContent = { Text(contact.email) },
            )
        }
    }
}
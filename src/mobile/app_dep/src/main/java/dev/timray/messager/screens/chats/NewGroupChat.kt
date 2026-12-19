package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.model.chats.AppScreensViewModel
import dev.timray.messager.model.chats.NewGroupChatViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.NewGroupChat>.content() {
    entry {
        val appScreensViewModel =
            hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
                factory.create()
            }
        val appScreensState by appScreensViewModel.state.collectAsState()
        val viewModel = hiltViewModel<
                NewGroupChatViewModel,
                NewGroupChatViewModel.Factory
                > { factory -> factory.create() }
        val state by viewModel.state.collectAsState()
        val navigator = LocalNavigator.currentOrThrow

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box {
                OutlinedTextField(
                    label = { Text("Group name") },
                    value = state.groupName,
                    onValueChange = {
                        viewModel.updatedGroupName(it)
                    },
                    isError = state.hasGroupNameError,
                    supportingText = {
                        if (state.hasGroupNameError) {
                            Text(state.errorMessage!!)
                        }
                    }
                )
            }
            HorizontalDivider(color = LocalColorScheme.current.outlineVariant)
            Box {
                Text(
                    text = "Contacts",
                    style =
                        LocalTypography
                            .current
                            .titleSmall
                            .copy(fontWeight = FontWeight.SemiBold)
                )
            }
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = appScreensState.contacts, key = { it.id }) { contact ->
                    ListItem(
                        modifier = Modifier.clickable(
                            enabled = true,
                            onClick = { viewModel.addOrRemoveMember(contact.id) }
                        ),
                        leadingContent = {
                            RadioButton(
                                onClick = { viewModel.addOrRemoveMember(contact.id) },
                                selected = state.selectedMemberIds.contains(contact.id)
                            )
                        },
                        headlineContent = { Text(contact.displayName) },
                        supportingContent = { Text(contact.email) },
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
            ) {
                Button(
                    onClick = { viewModel.submit() },
                    enabled = state.isReadyToSubmit
                ) {
                    Text("Submit")
                }
            }
        }
    }
}
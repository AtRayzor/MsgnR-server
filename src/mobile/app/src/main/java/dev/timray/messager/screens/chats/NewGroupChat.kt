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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.model.ChatsNavGroupViewModel
import dev.timray.messager.screens.chats.model.NewGroupChatIntent
import dev.timray.messager.screens.chats.model.NewGroupChatViewModel
import dev.timray.messager.screens.chats.model.getContacts
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<ChatsGroupKey>>())
class NewGroupChatView : ScreenView<ChatsGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
        entry<ChatScreensKey.NewGroupChat> { key ->
            val viewModel = localViewModel<ChatsGroupKey, NewGroupChatViewModel>(key)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val groupViewModel = sharedViewModel<ChatsNavGroupViewModel>(key.groupKey)
            val contacts = groupViewModel.getContacts()

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box {
                    OutlinedTextField(
                        label = { Text("Group name") },
                        value = state.groupName,
                        onValueChange = { value ->
                            viewModel.handle(NewGroupChatIntent.UpdateGroupName(value))
                        },
                        isError = state.hasGroupNameError,
                        supportingText = {
                            if (state.hasGroupNameError) {
                                Text(state.errorMessage!!)
                            }
                        },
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
                                .copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(items = contacts, key = { it.id }) { contact ->
                        ListItem(
                            modifier =
                                Modifier.clickable(
                                    enabled = true,
                                    onClick = {
                                        viewModel.handle(
                                            NewGroupChatIntent.AddOrRemoveMember(contact.id),
                                        )
                                    },
                                ),
                            leadingContent = {
                                RadioButton(
                                    onClick = {
                                        viewModel.handle(
                                            NewGroupChatIntent.AddOrRemoveMember(contact.id),
                                        )
                                    },
                                    selected = state.selectedMemberIds.contains(contact.id),
                                )
                            },
                            headlineContent = { Text(contact.displayName) },
                            supportingContent = { Text(contact.email) },
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.End)
                            .padding(top = 8.dp),
                ) {
                    Button(
                        onClick = { viewModel.handle(NewGroupChatIntent.Submit) },
                        enabled = state.isReadyToSubmit,
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}

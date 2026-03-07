package dev.timray.messager.screens.chats

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.localUserInfo
import dev.timray.messager.components.chats.ChatInputTextField
import dev.timray.messager.components.chats.ChatListItem
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.components.messages.ChatBubble
import dev.timray.messager.components.messages.MemberType
import dev.timray.messager.components.messages.MessageTarget
import dev.timray.messager.components.messages.MessagesDisplay
import dev.timray.messager.layout.AppLayout
import dev.timray.messager.layout.AppModalContentLayout
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.locationEntry
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography
import dev.timray.messager.ui.theme.onBackgroundDark

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.chatScreens() {

    locationEntry<AppNavDestination.ChatList>(
        backStackKey = AppBackStackKey
    ) { key ->
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val state by viewModel.state.collectAsState()
        val navigator = LocalNavigator.currentOrThrow

        AppLayout(
            floatingActionButton = {
                SmallFloatingActionButton(
                    onClick = {
                        navigator.navigate {
                            updateStack(AppBackStackKey) {
                                push(AppNavDestination.NewChat)
                            }
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Outlined.Edit, contentDescription = "start new chat")
                }
            },
            topBarActions = { TopBarActions(key) },
            bottomBar = { BottomBarActions(key) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                if (state.activeChats.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(state.activeChats, { it.id }) { chat ->
                            ChatListItem(
                                displayName = chat.groupName ?: chat.latestMessage?.senderName ?: "",
                                latestMessageText = chat.latestMessage?.text,
                                latestMessageTime = chat.latestMessage?.sentAt,
                                onClick = {
                                    navigator.navigate {
                                        updateStack(AppBackStackKey) {
                                            push(
                                                AppNavDestination.ActiveChat(
                                                    id = chat.id
                                                )
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Text("No chats were found.")
                    }
                }
            }
        }
    }

    entry<AppNavDestination.ActiveChat> { key ->
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val state by viewModel.state.collectAsState()
        val navigator = LocalNavigator.currentOrThrow
        val userInfo = localUserInfo.currentOrThrow

        val groups by remember {
            derivedStateOf {
                state.messages.groupBy {
                    it.sentAtDate
                }
            }
        }

        AppModalContentLayout(
            title = { Text("Chat") },
            onBackArrowClick = {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            },
            bottomBar = { BottomBarActions(key) }
        ) {
            ActiveChatLayout(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .fillMaxSize(),
                input = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ChatInputTextField(
                            value = state.inputMessageText,
                            onValueChange = { viewModel.updateMessageText(it) },
                            onDone = { viewModel.sendNewMessage() },
                            leadingActions = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.Outlined.EmojiEmotions,
                                    contentDescription = "emojis",
                                    tint = LocalColorScheme.current.onSurfaceVariant
                                )
                            },
                            trailingActions = {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = Icons.Outlined.Photo,
                                    contentDescription = "emojis",
                                    tint = LocalColorScheme.current.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            ) {
                MessagesDisplay {
                    groups.forEach { (date, messages) ->
                        group(key = "date:$date", title = date) {
                            items(
                                items = messages,
                                key = { it.id },
                                messageTarget = {
                                    if (it.senderId != userInfo.resourceId)
                                        MessageTarget.ToUser
                                    else MessageTarget.FromUser
                                }
                            ) { message ->
                                leading {
                                    if (message.senderId != userInfo.resourceId) {
                                        AvatarPlaceHolder(displayName = message.senderName ?: "")
                                    }
                                }

                                main {
                                    ChatBubble(
                                        id = message.id,
                                        title = message.senderName ?: "",
                                        time = message.sentAtTime,
                                        memberType =
                                            if (message.senderId != userInfo.resourceId)
                                                MemberType.Contact
                                            else MemberType.User
                                    ) {
                                        Text(message.text)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    locationEntry<AppNavDestination.NewChat>(backStackKey = AppBackStackKey) {
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val state by viewModel.state.collectAsState()
        val navigator = LocalNavigator.currentOrThrow

        AppModalContentLayout(
            title = { Text("New Chat") },
            onBackArrowClick = {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            }
        )
        {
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
    }

    locationEntry<AppNavDestination.NewGroupChat>(backStackKey = AppBackStackKey) { key ->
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

        AppModalContentLayout(
            title = { Text("New Group Chat") },
            onBackArrowClick = {
                navigator.navigate { updateStack(AppBackStackKey) { pop() } }
            }
        ) {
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
                            headlineContent = { Text(contact.name) },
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


    locationEntry<AppNavDestination.Menu>(
        backStackKey = AppBackStackKey,
    ) {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }

        AppModalContentLayout(
            title = { Text("Menu") },
            onBackArrowClick = {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            }
        ) {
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
                }
            }
        }
    }
}

@Composable
fun ActiveChatLayout(
    modifier: Modifier = Modifier,
    gap: Dp = 0.dp,
    input: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                input()
            }
        }
    }
}

@Composable
fun RowScope.TopBarActions(destination: AppNavDestination) {
    val navigator = LocalNavigator.currentOrThrow

    IconButton(
        onClick = {
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "more menu items"
        )
    }

    IconButton(
        onClick = {
            navigator.navigate {
                updateStack(AppBackStackKey) { push(AppNavDestination.Menu) }
            }
        }
    ) {
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = "more menu items"
        )
    }
}

@Composable
fun RowScope.BottomBarActions(destination: AppNavDestination) {

    NavigationBarItem(
        onClick = {},
        label = { Text("Chats") },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "chats"
            )
        },
        selected =
            destination is AppNavDestination.ChatList || destination is AppNavDestination.ActiveChat
    )
}

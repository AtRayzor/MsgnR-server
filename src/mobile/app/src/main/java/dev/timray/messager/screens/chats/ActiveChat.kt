package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.LocalUserInfo
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.chats.ChatInputTextField
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.messages.ChatBubble
import dev.timray.messager.components.messages.MemberType
import dev.timray.messager.components.messages.MessageTarget
import dev.timray.messager.components.messages.MessagesDisplay
import dev.timray.messager.model.chats.ActiveChatViewModel
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.ui.theme.LocalColorScheme
import kotlin.collections.component1
import kotlin.collections.component2

@Composable
fun ActiveChat(key: AppNavDestination.ActiveChat) {
    val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) }
    )
    val state by viewModel.state.collectAsState()
    val navigator = LocalNavigator.currentOrThrow
    val userInfo = LocalUserInfo.currentOrThrow

    val groups by remember {
        derivedStateOf {
            state.messages.groupBy {
                it.sentAtDate
            }
        }
    }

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

@Composable
fun ActiveChatTitle(key: AppNavDestination.ActiveChat) {
    val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
        creationCallback = { factory -> factory.create(key) }
    )
    val state by viewModel.state.collectAsState()
    val name = state.groupName ?: "Chat"

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AvatarPlaceHolder(displayName = name)
        Text(name)
    }
}
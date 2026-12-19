package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.chats.ChatInputTextField
import dev.timray.messager.components.chats.InsetImagesDisplay
import dev.timray.messager.components.chats.MessageImageDisplay
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.messages.ChatBubble
import dev.timray.messager.components.messages.ChatBubbleInset
import dev.timray.messager.components.messages.MemberType
import dev.timray.messager.components.messages.MessageTarget
import dev.timray.messager.components.messages.MessagesDisplay
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.chats.ActiveChatViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.ui.theme.LocalColorScheme


fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.ActiveChat>.content() {
    layout { content ->
        val colorScheme = LocalColorScheme.current
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val state by viewModel.state.collectAsState()
        val imageState by viewModel.imageState.collectAsState()
        val name = state.groupName ?: "Chat"

        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    title = name,
                    avatar = {
                        Avatar(displayName = name)
                    },
                    onBack = { navigator.navigate { updateStack { it.dropLast() } } },
                )
            }
        ) {
            ActiveChatLayout(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .fillMaxSize(),
                gap = 4.dp,
                input = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        ChatInputTextField(
                            value = state.inputMessageText,
                            onValueChange = { viewModel.updateMessageText(it) },
                            onDone = { viewModel.sendNewMessage() },
                            leadingActions = {
                                IconButton(
                                    modifier = Modifier.size(28.dp),
                                    onClick = {
                                        navigator.navigate {
                                            updateStack {
                                                it.push(
                                                    ChatNavDestinationKey.EmojiSelectorDrawer(
                                                        key
                                                    )
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EmojiEmotions,
                                        contentDescription = "emojis",
                                    )
                                }
                            },
                            trailingActions = {
                                IconButton(
                                    modifier = Modifier.size(28.dp),
                                    onClick = {
                                        navigator.navigate {
                                            updateStack {
                                                it.push(ChatNavDestinationKey.ActiveChatCamera(key))
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(24.dp),
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = "camera",
                                        tint = LocalColorScheme.current.onSurfaceVariant
                                    )
                                }
                            },
                            upperInsetContent = {
                                val bitmaps = imageState.items.mapNotNull { it.bitmap }
                                val target = state.inputMessageTarget
                                if (target != null && target.senderName != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ChatBubbleInset(
                                            modifier = Modifier.fillMaxWidth(),
                                            title = target.senderName,
                                            onCanceled = { viewModel.removeReplyTarget() }
                                        ) {
                                            Text(target.text)
                                        }
                                        if (bitmaps.isNotEmpty()) {
                                            InsetImagesDisplay(
                                                bitmaps = bitmaps
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                },
                content = content
            )
        }
    }

    entry {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val state by viewModel.state.collectAsState()
        val userInfo = LocalFullyAuthorizedUserInfo.currentOrThrow

        MessagesDisplay {
            state.displayMessages.forEach { (date, messages) ->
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
                                media = {
                                    if (message.photos.isNotEmpty()) {
                                        MessageImageDisplay(message.photos.map {
                                            PhotoInfo.create(
                                                route = it.src,
                                                altText = it.altText
                                            )
                                        })
                                    }
                                },
                                inset = {
                                    if (
                                        message.parentMessage != null
                                        && message.parentMessage.senderName != null
                                    ) {
                                        ChatBubbleInset(title = message.parentMessage.senderName) {
                                            Text(message.parentMessage.text)
                                        }
                                    }
                                },
                                memberType =
                                    if (message.senderId != userInfo.resourceId)
                                        MemberType.Contact
                                    else MemberType.User,
                                onLongClick = {
                                    navigator.navigate {
                                        updateStack {
                                            it.push(
                                                ChatNavDestinationKey.MessageActionsMenuKey(
                                                    messageId = message.id,
                                                    activeChatKey = key
                                                )
                                            )
                                        }
                                    }
                                }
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
private fun SmallIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
) {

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
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(modifier = Modifier.sizeIn(maxWidth = 650.dp)) {
                    content()
                }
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


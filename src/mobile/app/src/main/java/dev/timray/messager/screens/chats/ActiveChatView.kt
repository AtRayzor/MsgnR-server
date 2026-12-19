package dev.timray.messager.screens.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.messages.ChatBubble
import dev.timray.messager.components.messages.ChatBubbleInset
import dev.timray.messager.components.messages.MemberType
import dev.timray.messager.components.messages.MessageTarget
import dev.timray.messager.components.messages.MessagesDisplay
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.model.getFallbackColor
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.localAssistedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.ChatInputTextField
import dev.timray.messager.screens.chats.components.TopAppBar
import dev.timray.messager.screens.chats.components.messages.MessageImageDisplay
import dev.timray.messager.screens.chats.layout.ChatScreensLayout
import dev.timray.messager.screens.chats.model.ActiveChatIntent
import dev.timray.messager.screens.chats.model.ActiveChatState
import dev.timray.messager.screens.chats.model.ActiveChatViewModel
import dev.timray.messager.screens.chats.model.InputMessageState
import dev.timray.messager.screens.chats.model.create
import dev.timray.messager.screens.chats.model.getGroupMessages
import dev.timray.messager.ui.theme.LocalTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(
    AppScope::class,
    binding = binding<ScreenView<ChatsGroupKey>>(),
)
class ActiveChatView : ScreenView<ChatsGroupKey> {
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
            entry<ChatScreensKey.ActiveChat> { key ->
                val viewModel =
                    localAssistedViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory>(
                        key,
                    ) { create(key.id) }
                val state by viewModel.state.collectAsStateWithLifecycle()
                val inputState by viewModel.inputState.collectAsStateWithLifecycle()
                val userInfo = LocalFullyAuthorizedUserInfo.current

                when (val state = state) {
                    ActiveChatState.Loading -> {}

                    is ActiveChatState.Loaded -> {

                        ActiveChatLayout(
                            name = state.chatName,
                            avatarFallbackColor = state.avatarFallbackColor,
                            state = inputState,
                            updateMessage = { value ->
                                viewModel.handle(ActiveChatIntent.UpdateMessageInput(value))
                            },
                            onSendClicked = { viewModel.handle(ActiveChatIntent.SendMessage) },
                        ) {
                            MessagesDisplay {
                                state.messageGroups.forEach { (date, messageIds) ->
                                    group(key = "date:$date", title = date) {
                                        items(
                                            items =
                                                state.messageMap.getGroupMessages(
                                                    messageIds,
                                                ),
                                            key = { msg -> msg.id },
                                            messageTarget = {

                                                if (it.senderId != userInfo.resourceId) {
                                                    MessageTarget.ToUser
                                                } else {
                                                    MessageTarget.FromUser
                                                }
                                            },
                                        ) { message ->
                                            leading {
                                                if (message.senderId !=
                                                    userInfo.resourceId
                                                ) {
                                                    AvatarPlaceHolder(
                                                        displayName =
                                                            message.senderName ?: "",
                                                        fallbackColor = userInfo.getFallbackColor(),
                                                    )
                                                }
                                            }

                                            main {
                                                ChatBubble(
                                                    id = message.id,
                                                    title = message.senderName ?: "",
                                                    time = message.sentAtTime,
                                                    media = {
                                                        if (message.photos.isNotEmpty()) {
                                                            MessageImageDisplay(
                                                                message.photos.map {
                                                                    PhotoInfo.create(
                                                                        route = it.src,
                                                                        altText = it.altText,
                                                                    )
                                                                },
                                                            )
                                                        }
                                                    },
                                                    inset = {
                                                        message
                                                            .parentMessageId
                                                            ?.also { parentMessageId ->
                                                                state
                                                                    .messageMap[parentMessageId]
                                                                    ?.also { parentMessage ->
                                                                        val senderName =
                                                                            parentMessage.senderName

                                                                        if (senderName !=
                                                                            null
                                                                        ) {
                                                                            ChatBubbleInset(
                                                                                title = senderName,
                                                                            ) {
                                                                                Text(
                                                                                    parentMessage.text,
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                            }
                                                    },
                                                    memberType =
                                                        if (message.senderId !=
                                                            userInfo.resourceId
                                                        ) {
                                                            MemberType.Contact
                                                        } else {
                                                            MemberType.User
                                                        },
                                                    onLongClick = {
                                                        // TODO:  open message actions menu
                                                    },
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
            }
        }
}

@Composable
fun ActiveChatLayoutCore(
    modifier: Modifier = Modifier,
    gap: Dp = 0.dp,
    input: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Box(modifier = Modifier.navigationBarsPadding()) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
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
                    horizontalArrangement = Arrangement.Center,
                ) {
                    input()
                }
            }
        }
    }
}

@Composable
private fun ActiveChatLayout(
    name: String,
    avatarFallbackColor: Color,
    state: InputMessageState,
    updateMessage: (String) -> Unit,
    onSendClicked: () -> Unit,
    content: @Composable () -> Unit,
) {
    ChatScreensLayout(
        topBar = {
            TopAppBar(
                enableBack = true,
                title = name,
                avatar = {
                    Avatar(displayName = name, fallbackColor = avatarFallbackColor)
                },
            )
        },
    ) {
        ActiveChatLayoutCore(
            modifier =
                Modifier
                    .padding(bottom = 4.dp)
                    .fillMaxSize(),
            gap = 4.dp,
            input = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    ChatInputTextField(
                        value = state.messageText,
                        onValueChange = updateMessage,
                        onDone = { onSendClicked() },
                        leadingActions = {
                            IconButton(
                                modifier = Modifier.size(28.dp),
                                onClick = {
                                    // TODO: navigate to drawer
                                },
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
                                    // open camera view
                                },
                            ) {
                                Icon(
                                    modifier = Modifier.size(24.dp),
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = "camera",
                                    tint = LocalTheme.current.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        upperInsetContent = {
                            /*val bitmaps = imageState.items.mapNotNull { it.bitmap }
                            val target = state.inputMessageTarget
                            if (target != null && target.senderName != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ChatBubbleInset(
                                        modifier = Modifier.fillMaxWidth(),
                                        title = target.senderName,
                                        onCanceled = { viewModel.removeReplyTarget() },
                                    ) {
                                        Text(target.text)
                                    }
                                    if (bitmaps.isNotEmpty()) {
                                        InsetImagesDisplay(
                                            bitmaps = bitmaps,
                                        )
                                    }
                                }
                            }*/
                        },
                    )
                }
            },
            content = content,
        )
    }
}

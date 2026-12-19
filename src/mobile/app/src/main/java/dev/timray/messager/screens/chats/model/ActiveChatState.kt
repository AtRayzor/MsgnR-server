package dev.timray.messager.screens.chats.model

import androidx.compose.ui.graphics.Color
import dev.timray.messager.core.chats.Message

data class MessageGroup(
    val date: String,
    val messageIds: Set<String>,
)

data class InputMessageState(
    val messageText: String = "",
    val messageTextError: String? = null,
)

sealed interface ActiveChatState {
    object Loading : ActiveChatState

    data class Loaded(
        val chatName: String,
        val avatarFallbackColor: Color,
        val messageMap: Map<String, Message>,
        val messageGroups: List<MessageGroup>,
    ) : ActiveChatState
}

fun Map<String, Message>.getGroupMessages(messageIds: Set<String>) =
    filterKeys { id -> messageIds.contains(id) }
        .values
        .toList()

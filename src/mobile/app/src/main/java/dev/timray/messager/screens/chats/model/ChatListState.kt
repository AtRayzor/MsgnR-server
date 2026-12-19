package dev.timray.messager.screens.chats.model

import dev.timray.messager.screens.chats.components.ChatListItemContent

data class ChatListState(
    val chatList: List<ChatListItemContent> = emptyList(),
)

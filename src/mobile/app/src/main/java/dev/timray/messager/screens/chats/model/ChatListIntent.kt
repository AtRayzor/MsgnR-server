package dev.timray.messager.screens.chats.model

sealed interface ChatListIntent {
    data class OpenChat(
        val id: String,
    ) : ChatListIntent
}

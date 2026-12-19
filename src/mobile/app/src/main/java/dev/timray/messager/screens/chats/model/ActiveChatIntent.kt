package dev.timray.messager.screens.chats.model

sealed interface ActiveChatIntent {
    data class UpdateMessageInput(
        val text: String,
    ) : ActiveChatIntent

    object SendMessage : ActiveChatIntent
}

package dev.timray.messager.core.chats

data class DateMessagesGroup(
    val date: String,
    val messages: List<Message>,
)
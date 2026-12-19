package dev.timray.messager.data.remote.dtos.messages

data class AddMessageReactionCommandDto(
    val conversationId: String,
    val messageId: String,
    val reactorId: String,
    val symbol: String,
)

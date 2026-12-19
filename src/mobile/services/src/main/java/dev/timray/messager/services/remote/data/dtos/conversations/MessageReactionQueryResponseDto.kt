package dev.timray.messager.services.remote.data.dtos.conversations

data class MessageReactionQueryResponseDto(
    val messageId: String,
    val reactorId: String,
    val symbol: String,
)

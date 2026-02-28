package dev.timray.messager.data.dtos.conversations

data class MessagesQueryResponseDto(
    val id: String,
    val text: String,
    val senderId: String,
    val senderName: String?,
    val sentAt: String,
    val editedAt: String?,
)
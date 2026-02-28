package dev.timray.messager.data.contracts.conversations

data class MessagesQueryEndpointResponseModel(
    val id: String,
    val text: String,
    val senderId: String,
    val senderName: String?,
    val sentAt: Long,
    val editedAt: Long?,
)


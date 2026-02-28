package dev.timray.messager.data.contracts.hub

data class ServerToClientMessage(
    val conversationId: String,
    val messageId: String,
    val senderDisplayName: String,
    val senderId: String,
    val text: String,
    val sentAt: Long,
    val editedAt: Long? = null,
)
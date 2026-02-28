package dev.timray.messager.data.contracts.hub

data class ClientToServerMessage(
    val id: String?,
    val conversationId: String?,
    val targetUserId: String?,
    val text: String,
    val sentAt: Long,
    val editedAt: Long?
)

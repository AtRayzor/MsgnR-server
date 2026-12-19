package dev.timray.messager.services.data.remote.contracts.hub

data class ClientToServerMessage(
    val id: String? = null,
    val conversationId: String? = null,
    val targetUserId: String? = null,
    val parentId: String? = null,
    val text: String,
    val sentAt: Long,
    val editedAt: Long? = null,
)

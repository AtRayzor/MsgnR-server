package dev.timray.messager.services.data.remote.contracts.hub

data class ServerToClientMessage(
    val messageId: String,
    val conversationId: String,
    val groupId: String,
    val action: String,
)

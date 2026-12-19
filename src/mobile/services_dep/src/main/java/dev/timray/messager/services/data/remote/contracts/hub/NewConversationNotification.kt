package dev.timray.messager.services.data.remote.contracts.hub

data class NewConversationNotification(
    val conversationId: String,
    val groupId: String,
)

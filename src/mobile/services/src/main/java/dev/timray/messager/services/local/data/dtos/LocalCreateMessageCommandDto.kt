package dev.timray.messager.services.local.data.dtos

data class LocalCreateMessageCommandDto(
    val conversationId: String,
    val text: String,
    val senderId: String,
    val sentByUser: Boolean,
    val senderName: String,
    val parentId: String?,
)

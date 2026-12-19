package dev.timray.messager.data.remote.dtos.messages

sealed interface SendMessageRequestDto {
    val senderId: String
    val text: String

    data class InNewConversation(
        val idempotencyId: String,
        override val senderId: String,
        val targetId: String,
        val sentAt: Long,
        val parentId: String?,
        override val text: String,
    ) : SendMessageRequestDto

    data class New(
        val idempotencyId: String,
        val conversationId: String,
        override val senderId: String,
        val sentAt: Long,
        val parentId: String?,
        override val text: String,
    ) : SendMessageRequestDto

    data class Edited(
        val id: String,
        val conversationId: String,
        override val senderId: String,
        val editedAt: Long,
        override val text: String,
    ) : SendMessageRequestDto
}

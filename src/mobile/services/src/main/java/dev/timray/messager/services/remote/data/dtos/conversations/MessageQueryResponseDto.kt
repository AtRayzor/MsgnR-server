package dev.timray.messager.services.remote.data.dtos.conversations

import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

data class MessagesQueryResponseDto(
    val id: String,
    val idempotencyId: String,
    val conversationId: String,
    val text: String,
    val senderId: String,
    val parentId: String?,
    val commentIds: List<String>,
    val senderName: String,
    val sentAt: Long,
    val editedAt: Long?,
    val photos: List<ImageResponseDto>,
    val reactions: List<MessageReactionQueryResponseDto>,
)

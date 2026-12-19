package dev.timray.messager.data.dtos.conversations

import dev.timray.messager.data.remote.dtos.media.ImageQueryResponseDto
import dev.timray.messager.data.remote.dtos.messages.MessageReactionQueryResponseDto

data class MessagesQueryDto(
    val id: Long,
    val conversationId: String,
    val text: String,
    val senderId: String,
    val senderName: String?,
    val parentId: Long?,
    val commentIds: List<String>?,
    val photos: List<ImageQueryResponseDto>,
    val reactions: List<MessageReactionQueryResponseDto>,
    val sentAtDate: String,
    val sentAtTime: String,
    val editedAt: String?,
    val parentMessage: MessagesQueryDto? = null,
)

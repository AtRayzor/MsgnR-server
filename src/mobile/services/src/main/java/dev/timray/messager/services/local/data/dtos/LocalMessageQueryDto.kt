package dev.timray.messager.services.local.data.dtos

import kotlinx.datetime.LocalDateTime

data class LocalMessageQueryDto(
    val id: String,
    val conversationId: String,
    val text: String,
    val senderId: String,
    val senderName: String?,
    val senderAvatarFallbackColor: String,
    val parentId: String?,
    val commentIds: List<String>?,
    val photos: List<LocalImageQueryDto>,
    val reactions: List<LocalMessageReactionDto>,
    val sentAt: LocalDateTime,
    val editedAt: LocalDateTime?,
)

package dev.timray.messager.data.remote.contracts.conversation

import android.annotation.SuppressLint
import dev.timray.messager.data.remote.contracts.media.ImageResponse
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MessagesQueryResponse(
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
    val photos: List<ImageResponse>,
    val reactions: List<MessageReactionQueryResponse>,
)

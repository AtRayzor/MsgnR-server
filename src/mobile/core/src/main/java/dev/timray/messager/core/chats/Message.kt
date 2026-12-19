package dev.timray.messager.core.chats

import dev.timray.messager.core.PhotoInfo

data class Message(
    val id: String,
    val text: String,
    val senderId: String,
    val senderName: String?,
    val photos: List<PhotoInfo>,
    val sentAtTime: String,
    val sentAtDate: String,
    val editAtTime: String?,
    val parentMessageId: String?,
    val reactions: List<MessageReactionGroup>,
)

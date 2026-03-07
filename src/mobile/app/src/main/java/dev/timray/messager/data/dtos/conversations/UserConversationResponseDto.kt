package dev.timray.messager.data.dtos.conversations

data class UserConversationResponseDto(
    val id: String,
    val groupId: String,
    val groupName: String?,
    val latestMessage: LatestMessageDto?,
) {
    data class LatestMessageDto(
        val id: String,
        val text: String,
        val senderName: String,
        val sentAt: String,
        val editedAt: String?
    )
}
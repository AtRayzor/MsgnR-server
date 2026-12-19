package dev.timray.messager.services.remote.data.dtos.conversations

data class ConversationQueryResponseDto(
    val id: String,
    val groupId: String,
    val ownerId: String,
    val groupName: String?,
    val fallbackColor: String,
    val groupMemberIds: List<String>,
    val messageCount: Int,
)

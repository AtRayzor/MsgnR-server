package dev.timray.messager.data.contracts.conversations


data class ConversationQueryEndpointResponseModel(
    val id: String,
    val groupId: String,
    val ownerId: String,
    val groupName: String?,
    val groupMemberIds: List<String>,
    val messageCount: Int
)

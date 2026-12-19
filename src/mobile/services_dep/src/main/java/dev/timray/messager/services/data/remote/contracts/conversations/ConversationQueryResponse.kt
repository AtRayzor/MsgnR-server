package dev.timray.messager.services.data.remote.contracts.conversations

import kotlinx.serialization.Serializable

@Serializable
data class ConversationQueryResponse(
    val id: String,
    val groupId: String,
    val ownerId: String,
    val groupName: String?,
    val groupMemberIds: List<String>,
    val messageCount: Int,
)

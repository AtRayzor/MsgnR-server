package dev.timray.messager.services.data.remote.contracts.conversations

import kotlinx.serialization.Serializable

@Serializable
data class ConversationQueryParams(
    val conversationId: String,
)

@Serializable
data class ConversationQuery(
    val params: ConversationQueryParams,
)

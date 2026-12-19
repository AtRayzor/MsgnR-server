package dev.timray.messager.services.data.remote.contracts.messages

import kotlinx.serialization.Serializable

@Serializable
data class RemoveMessageReactionCommandParams(
    val conversationId: String,
    val messageId: String,
    val reactorId: String,
)

@Serializable
data class RemoveMessageReactionCommand(
    val params: RemoveMessageReactionCommandParams,
)

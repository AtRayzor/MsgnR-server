package dev.timray.messager.services.data.remote.contracts.messages

import kotlinx.serialization.Serializable

@Serializable
interface MessageReactionQueryResponse {
    val messageId: String
    val reactorId: String
    val symbol: String
}

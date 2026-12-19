package dev.timray.messager.services.data.remote.contracts.messages

import kotlinx.serialization.Serializable

@Serializable
data class MessageQueryParams(
    val id: String,
)

@Serializable
data class MessageQuery(
    val params: MessageQueryParams,
)

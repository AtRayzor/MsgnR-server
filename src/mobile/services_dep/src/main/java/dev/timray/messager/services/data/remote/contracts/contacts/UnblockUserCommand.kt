package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class UnblockUserCommandPayload(
    val blockId: String,
)

@Serializable
data class UnblockUserCommand(
    val payload: UnblockUserCommandPayload,
)

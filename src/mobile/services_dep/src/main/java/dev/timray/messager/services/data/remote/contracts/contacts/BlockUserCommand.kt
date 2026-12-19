package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class BlockUserCommandPayload(
    val targetId: String,
)

@Serializable
data class BlockUserCommand(
    val payload: BlockUserCommandPayload,
)

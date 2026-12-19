package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class AddContactCommandPayload(
    val targetId: String,
)

@Serializable
data class AddContactCommand(
    val payload: AddContactCommandPayload,
)

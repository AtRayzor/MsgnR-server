package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class RemoveContactCommandParams(
    val contactId: String,
)

@Serializable
data class RemoveContactCommand(
    val params: RemoveContactCommandParams,
)

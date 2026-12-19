package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class ContactQueryParams(
    val contactId: String,
    val addressBookId: String,
)

@Serializable
data class ContactQuery(
    val params: ContactQueryParams,
)

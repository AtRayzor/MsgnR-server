package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class ContactsQueryParams(
    val addressBookId: String,
    val contactId: String,
)

@Serializable
data class ContactsQuery(
    val params: ContactsQueryParams,
)

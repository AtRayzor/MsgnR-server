package dev.timray.messager.services.data.remote.contracts.contacts

import kotlinx.serialization.Serializable

@Serializable
data class UserSearchQueryParams(
    val q: String,
    val type: String,
)

@Serializable
data class ContactsSearchQuery(
    val params: UserSearchQueryParams,
)

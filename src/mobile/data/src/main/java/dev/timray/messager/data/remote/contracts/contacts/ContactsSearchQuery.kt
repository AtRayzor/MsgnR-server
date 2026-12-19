@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.contacts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class UserSearchQueryParams(
    val q: String,
    val searchTypes: List<String>,
)

@Serializable
data class ContactsSearchQuery(
    val params: UserSearchQueryParams,
)

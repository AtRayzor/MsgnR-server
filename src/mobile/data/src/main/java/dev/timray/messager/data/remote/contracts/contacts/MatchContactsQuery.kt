@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.contacts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class MatchContactsQueryParams(
    val number: String?,
    val email: String?,
    val displayName: String?,
)

@Serializable
data class MatchContactsQuery(
    val params: List<MatchContactsQueryParams>,
)

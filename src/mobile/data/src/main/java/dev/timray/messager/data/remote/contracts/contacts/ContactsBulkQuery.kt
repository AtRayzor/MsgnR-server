@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.contacts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class ContactsBulkQueryParams(
    val afterTime: Long,
)

@Serializable
data class ContactsBulkQuery(
    val params: ContactsBulkQueryParams,
)

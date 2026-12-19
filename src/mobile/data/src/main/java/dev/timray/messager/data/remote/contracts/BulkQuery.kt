
@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface BulkQueryParams {
    @Serializable
    @SerialName("ByDelta")
    data class ByDelta(
        val afterTime: Long,
    ) : BulkQueryParams

    @Serializable
    @SerialName("ByResourceIds")
    data class ByResourceIds(
        val resourceIds: List<String>,
    ) : BulkQueryParams
}

@Serializable
data class BulkQuery(
    val params: BulkQueryParams,
)

@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.accounts

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class UpdatedEmailStatus {
    @SerialName("Verified")
    VERIFIED,

    @SerialName("Modified")
    MODIFIED,
}

@Serializable
data class UpdateEmailVerificationStatusRequestPayload(
    val email: String,
    val staus: UpdatedEmailStatus,
)

@Serializable
data class UpdateEmailVerificationStatusRequest(
    val payload: UpdateEmailVerificationStatusRequestPayload,
)

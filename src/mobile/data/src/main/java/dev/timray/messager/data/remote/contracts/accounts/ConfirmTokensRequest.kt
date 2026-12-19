@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.services.data.remote.contracts.accounts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmTokensRequestParams(
    val kind: String,
    val code: String,
    val email: String,
)

@Serializable
data class ConfirmTokensRequest(
    val params: dev.timray.messager.services.data.remote.contracts.accounts.ConfirmTokensRequestParams,
)

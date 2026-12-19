package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensRequestPayload(
    val refreshToken: String,
)

@Serializable
data class RefreshTokensRequest(
    val payload: dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequestPayload,
)

package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensRequestModel(
    val refreshToken: String,
    val refreshTokenReturnMethod: String = "Body"
)

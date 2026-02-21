package dev.timray.messager.data.contracts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensRequestModel(
    val refreshToken: String,
    val refreshTokenReturnMethod: String = "Body"
)

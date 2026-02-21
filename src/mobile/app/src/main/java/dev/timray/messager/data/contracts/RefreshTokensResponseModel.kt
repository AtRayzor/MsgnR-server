package dev.timray.messager.data.contracts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensResponseModel (val accessToken: String, val refreshToken: String)
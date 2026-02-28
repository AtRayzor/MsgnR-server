package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensResponseModel (val accessToken: String, val refreshToken: String)
package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokensResponse(
    override val accessToken: String,
    override val refreshToken: String,
) : TokenResponse

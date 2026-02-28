package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class SignInEndpointResponseModel(
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val emailStatus: String,
    val status: String,
)
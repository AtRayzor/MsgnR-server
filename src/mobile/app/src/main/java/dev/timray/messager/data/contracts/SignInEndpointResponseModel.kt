package dev.timray.messager.data.contracts

import dev.timray.messager.domains.accounts.EmailStatus

data class SignInEndpointResponseModel(
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val emailStatus: String,
    val status: String,
)
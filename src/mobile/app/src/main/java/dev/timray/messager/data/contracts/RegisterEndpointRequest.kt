package dev.timray.messager.data.contracts

import dev.timray.messager.domains.accounts.AuthStage

data class RegisterEndpointRequest(
    val stage: String?,
    val email: String?,
    val password: String?,
    val repeatedPassword: String?
)

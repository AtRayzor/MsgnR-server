package dev.timray.messager.services.account

import kotlinx.coroutines.flow.Flow

interface AccessTokenProvider {
    val tokenFlow: Flow<String>

    val tokenOrNull: String?
}

val AccessTokenProvider.token: String
    get() = tokenOrNull ?: error("The user is not authorized.")

val AccessTokenProvider.authorizationHeaderValue: String
    get() = "Bearer $token"

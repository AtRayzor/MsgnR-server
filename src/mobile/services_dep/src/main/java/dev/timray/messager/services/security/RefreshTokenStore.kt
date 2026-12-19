package dev.timray.messager.services.security

import kotlinx.coroutines.flow.Flow

interface RefreshTokenStore {
    val refreshTokenFlow: Flow<AuthenticationToken>

    fun setToken(token: String)

    fun removeToken()
}

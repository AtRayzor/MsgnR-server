package dev.timray.messager.services.account

import kotlinx.coroutines.flow.Flow

interface RefreshTokenStore {
    val refreshTokenFlow: Flow<TokenResult>

    fun setToken(token: String)

    fun removeToken()
}

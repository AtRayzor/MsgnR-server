package dev.timray.messager.services.security

sealed interface AuthenticationTokens {
    object None : AuthenticationTokens

    data class RefreshOnly(
        val refreshToken: AuthenticationToken,
    ) : AuthenticationTokens

    data class Both(
        val accessToken: AuthenticationToken,
        val refreshToken: AuthenticationToken,
    ) : AuthenticationTokens
}

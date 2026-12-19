package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import io.ktor.client.plugins.auth.providers.BearerTokens

fun AuthenticationTokens.toBearerTokens() =
    when (this) {
        is AuthenticationTokens.Both
        if accessToken is AuthenticationToken.Some &&
            refreshToken is AuthenticationToken.Some -> {
            BearerTokens(accessToken.token.token, refreshToken.token.token)
        }

        else -> {
            null
        }
    }

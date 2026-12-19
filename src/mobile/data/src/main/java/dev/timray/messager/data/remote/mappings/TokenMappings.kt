package dev.timray.messager.data.remote.mappings

import dev.timray.messager.services.account.AuthenticationTokens
import io.ktor.client.plugins.auth.providers.BearerTokens

fun AuthenticationTokens.toBearerTokens() =
    when (this) {
        is AuthenticationTokens.Both,
        -> {
            BearerTokens(accessToken.token, refreshToken.token)
        }

        else -> {
            null
        }
    }

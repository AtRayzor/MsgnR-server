package dev.timray.messager.services.security

import com.auth0.jwt.JWT
import com.auth0.jwt.interfaces.DecodedJWT
import kotlin.time.Clock
import kotlin.time.toJavaInstant

enum class TokenInvalidReason {
    Expired,
}

sealed interface AuthenticationToken {
    object None : AuthenticationToken

    sealed interface Some : AuthenticationToken {
        val token: DecodedJWT
    }

    data class Invalid(
        override val token: DecodedJWT,
        val reason: TokenInvalidReason,
    ) : Some

    data class Valid(
        override val token: DecodedJWT,
    ) : Some
}

fun readAndValidateToken(token: String): AuthenticationToken.Some =
    JWT.decode(token).let { decoded ->
        if (decoded.expiresAtAsInstant > Clock.System.now().toJavaInstant()) {
            AuthenticationToken.Valid(decoded)
        } else {
            AuthenticationToken.Invalid(decoded, TokenInvalidReason.Expired)
        }
    }

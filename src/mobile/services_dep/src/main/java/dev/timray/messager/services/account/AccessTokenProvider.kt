package dev.timray.messager.services.account

import com.auth0.jwt.interfaces.DecodedJWT
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import dev.timray.messager.services.state.AccessKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import javax.inject.Inject

interface AccessTokenProvider {
    val tokenFlow: Flow<AccessKey>

    val tokenOrNull: AccessKey?

    val token: AccessKey
        get() = tokenOrNull ?: error("The user is not authorized.")

    fun getAuthorizationHeaderValue(): String
}

class CoreAccessTokenProvider
    @Inject
    constructor(
        private val authTokenStore: AuthenticationTokensStore,
    ) : AccessTokenProvider {
        override val tokenFlow: Flow<AccessKey> =
            authTokenStore.authTokensFlow.mapNotNull { tokens -> mapTokenToAccessKey(tokens) }

        override val tokenOrNull: AccessKey?
            get() = mapTokenToAccessKey(authTokenStore.authTokens)

        override val token: AccessKey
            get() = tokenOrNull ?: error("The user is not authorized.")

        override fun getAuthorizationHeaderValue() = "Bearer $token"
    }

private fun mapTokenToAccessKey(tokens: AuthenticationTokens): AccessKey? {
    val bothTokens = tokens as? AuthenticationTokens.Both ?: return null
    val accessToken =
        (tokens.accessToken as? AuthenticationToken.Valid)?.token as? DecodedJWT
            ?: return null

    return AccessKey(
        accessToken.token,
        accessToken.expiresAt.toInstant().epochSecond,
    )
}

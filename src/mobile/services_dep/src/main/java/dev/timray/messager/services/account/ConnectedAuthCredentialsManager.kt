package dev.timray.messager.services.account

import com.auth0.jwt.interfaces.DecodedJWT
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectedAuthCredentialsManager
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
        private val tokenStore: AuthenticationTokensStore,
        private val accountEventDispatcher: AccountEventDispatcher,
        private val tokenRefresher: AuthTokenRefresher,
    ) {
        private var job: Job? = null

        fun start() {
            if (job != null) {
                return
            }

            job = launchTokenListenerJob()
        }

        fun stop() {
            job?.cancel()
            job = null
        }

        private fun launchTokenListenerJob() =
            coroutineScope.launch {
                tokenStore.authTokensFlow.collect { tokens -> handleCollectedAuthTokens(tokens) }
            }

        private suspend fun handleCollectedAuthTokens(tokens: AuthenticationTokens) {
            when (tokens) {
                is AuthenticationTokens.Both
                if tokens.refreshToken is AuthenticationToken.Valid &&
                    tokens.accessToken is AuthenticationToken.Valid &&
                    tokens.accessToken.token.resourceId != null -> {
                    val decodedAccessToken = tokens.accessToken.token
                    accountEventDispatcher.dispatch(
                        AccountEvent.ConnectedAuthenticationSuccessful(
                            accountId = decodedAccessToken.id,
                            resourceId = decodedAccessToken.resourceId!!,
                        ),
                    )
                }

                is AuthenticationTokens.RefreshOnly if tokens.refreshToken is AuthenticationToken.Valid -> {
                    handleRefreshOnly(tokens.refreshToken.token)
                }

                else -> {
                    accountEventDispatcher.dispatch(AccountEvent.AuthenticationFailed)
                }
            }
        }

        private suspend fun handleRefreshOnly(refresh: DecodedJWT) {
            when (val result = tokenRefresher.refreshTokens(refresh.token)) {
                is RefreshTokensResult.Success
                if result.tokens.accessToken is AuthenticationToken.Valid && result.tokens.refreshToken is AuthenticationToken.Valid -> {
                }

                else -> {
                    tokenStore.clear()
                    accountEventDispatcher.dispatch(AccountEvent.AuthenticationFailed)
                }
            }
        }
    }

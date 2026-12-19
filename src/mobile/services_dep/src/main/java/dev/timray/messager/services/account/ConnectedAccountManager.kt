package dev.timray.messager.services.account

import com.auth0.jwt.interfaces.DecodedJWT
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.data.remote.contracts.accounts.TokenResponse
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

interface AuthorizationHandler {
    fun authorize(tokenResponse: TokenResponse)

    fun unauthorize()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthorizationManagerModule

@Singleton
class ConnectedAccountManager
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val accountEventDispatcher: AccountEventDispatcher,
        private val accountStateStore: AccountStateStore,
        private val tokensStore: AuthenticationTokensStore,
        private val tokenRefresher: AuthTokenRefresher,
    ) : AccountStateProvider by accountStateStore,
        AccountManager {
        var managerJob: Job? = null

        override fun start() {
            if (managerJob != null) {
                return
            }
            managerJob = coroutineScope.launch { loadInitialServices() }
        }

        override fun stop() {
            managerJob?.cancel()
            managerJob = null
        }

        private suspend fun loadInitialServices() =
            coroutineScope {
                launch { collectRefreshTokens() }

                launch {
                }
            }

        private suspend fun collectRefreshTokens() {
            tokensStore.authTokensFlow.collect { tokens ->
                when (tokens) {
                    is AuthenticationTokens.Both if tokens.refreshToken is AuthenticationToken.Valid &&
                        tokens.accessToken is AuthenticationToken.Some -> {
                        val refreshToken = tokens.refreshToken as AuthenticationToken.Valid
                        val decodedRefreshToken = (refreshToken.token as DecodedJWT)
                        val resourceId =
                            decodedRefreshToken.claims["ref_id"]
                                ?.asString() ?: return@collect

                        if (tokens.accessToken is AuthenticationToken.Invalid) {
                            refreshTokens(decodedRefreshToken.token)
                            return@collect
                        }

                        accountEventDispatcher.dispatch(
                            AccountEvent.ConnectedAuthenticationSuccessful(decodedRefreshToken.subject, resourceId),
                        )
                    }

                    is AuthenticationTokens.RefreshOnly if tokens.refreshToken is AuthenticationToken.Some -> {
                        val refreshToken = tokens.refreshToken as AuthenticationToken.Valid
                        val decodedRefreshToken = (refreshToken.token as DecodedJWT)
                        refreshTokens(decodedRefreshToken.token)
                    }

                    else -> {
                        accountEventDispatcher.dispatch(AccountEvent.AuthenticationFailed)
                    }
                }
            }
        }

        private suspend fun refreshTokens(refreshToken: String) {
            when (val response = tokenRefresher.refreshTokens(refreshToken)) {
                RefreshTokensResult.Failure -> {
                    tokensStore.clear()
                }

                is RefreshTokensResult.Success -> {
                    if (response.tokens.accessToken !is AuthenticationToken.Some ||
                        response.tokens.refreshToken !is AuthenticationToken.Some
                    ) {
                        tokensStore.clear()
                        return
                    }

                    val accessToken =
                        ((response.tokens.accessToken as AuthenticationToken.Valid).token as DecodedJWT)
                    val refreshToken = response.tokens.refreshToken as AuthenticationToken.Valid
                    val decodedRefreshToken = (refreshToken.token as DecodedJWT)

                    tokensStore.storeTokens(accessToken.token, decodedRefreshToken.token)
                }
            }
        }
    }

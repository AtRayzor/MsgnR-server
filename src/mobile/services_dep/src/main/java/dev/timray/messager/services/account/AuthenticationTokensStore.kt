package dev.timray.messager.services.account

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import dev.timray.messager.services.security.RefreshTokenStore
import dev.timray.messager.services.security.readAndValidateToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthenticationTokensStore
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val store: RefreshTokenStore,
    ) {
        @Volatile
        private var rawAccessToken: String? = null

        private var storeJob: Job? = null
        private val lock = Mutex()
        val authTokensFlow: Flow<AuthenticationTokens>
            field = MutableStateFlow<AuthenticationTokens>(AuthenticationTokens.None)

        val authTokens: AuthenticationTokens
            get() = authTokensFlow.value

        fun start() {
            coroutineScope.launch { listenForRefreshTokens() }
        }

        fun stop() {
            storeJob?.cancel()
            storeJob = null
        }

        fun storeTokens(
            rawAccessToken: String,
            rawRefreshToken: String,
        ) {
            this.rawAccessToken = rawAccessToken
            store.setToken(rawRefreshToken)
        }

        fun clear() {
            coroutineScope.launch { store.removeToken() }
        }

        private suspend fun listenForRefreshTokens() {
            store.refreshTokenFlow.collect { token ->
                updateTokens { authTokens ->
                    when (token) {
                        AuthenticationToken.None -> {
                            AuthenticationTokens.None
                        }

                        else -> {
                            when (authTokens) {
                                is AuthenticationTokens.Both -> {
                                    authTokens.copy(refreshToken = token)
                                }

                                AuthenticationTokens.None -> {
                                    AuthenticationTokens.RefreshOnly(token)
                                }

                                is AuthenticationTokens.RefreshOnly -> {
                                    rawAccessToken.let { raw ->
                                        if (raw == null) {
                                            authTokens.copy(refreshToken = token)
                                        } else {
                                            val decoded = readAndValidateToken(raw)
                                            // TODO(Apply lock to rawAccessToken.)
                                            rawAccessToken = null
                                            AuthenticationTokens.Both(accessToken = decoded, refreshToken = authTokens.refreshToken)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        private suspend fun updateTokens(updater: (AuthenticationTokens) -> AuthenticationTokens) =
            lock.withLock {
                authTokensFlow.update(updater)
            }
    }

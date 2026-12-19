package dev.timray.messager.services.account

import com.auth0.jwt.interfaces.DecodedJWT
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.Connected
import dev.timray.messager.di.Disconnected
import dev.timray.messager.services.state.AccountEvent
import dev.timray.messager.services.state.AppEventPublisher
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal sealed interface AuthTokensListener {
    fun start()

    fun stop()
}

abstract class AuthTokensListenerBase(
    private val coroutineScope: CoroutineScope,
    protected val authTokenStore: AuthenticationTokensStore,
    protected val appEventPublisher: AppEventPublisher,
) : AuthTokensListener {
    private val syncLock = Any()
    private var job: Job? = null

    override fun start() =
        synchronized(syncLock) {
            if (job?.isActive == true) {
                return@synchronized
            }

            authTokenStore.start()
            job = launchJob()
        }

    override fun stop() =
        synchronized(syncLock) {
            job?.cancel()
            job = null
            authTokenStore.stop()
        }

    protected open suspend fun handleRefreshTokenOnly(token: DecodedJWT) {
    }

    private fun launchJob() =
        coroutineScope.launch {
            authTokenStore.authTokensFlow.collect { tokens ->
                appEventPublisher.publish(AccountEvent.CheckingCredentials).join()
                handleTokens(tokens)
            }
        }

    protected suspend fun handleTokens(
        tokens: AuthenticationTokens,
        wasRefreshed: Boolean = false,
    ) {
        if (wasRefreshed) {
            when (tokens) {
                is AuthenticationTokens.Both -> {
                    authTokenStore.storeTokens(tokens)
                }

                else -> {
                    authTokenStore.clear()
                }
            }

            return
        }

        when (tokens) {
            is AuthenticationTokens.Both -> {
                val resourceId =
                    tokens.accessToken.resourceId.let { resId ->
                        if (resId == null) {
                            appEventPublisher.publish(AccountEvent.AuthenticationFailed).join()
                            return
                        }
                        resId
                    }
                appEventPublisher
                    .publish(
                        AccountEvent.AuthenticationSuccessful(accountId = tokens.accessToken.id, resourceId = resourceId),
                    ).join()
            }

            is AuthenticationTokens.RefreshOnly -> {
                handleRefreshTokenOnly(tokens.refreshToken)
            }

            else -> {
                appEventPublisher.publish(AccountEvent.AuthenticationFailed)
            }
        }
    }
}

@ContributesBinding(AppScope::class, binding = binding<@Disconnected AuthTokensListener>())
@SingleIn(AppScope::class)
class DisconnectedAuthTokensListener(
    @AppCoroutineScope coroutineScope: CoroutineScope,
    authTokenStore: AuthenticationTokensStore,
    appEventDispatcher: AppEventPublisher,
) : AuthTokensListenerBase(
        coroutineScope,
        authTokenStore,
        appEventDispatcher,
    ) {
    override suspend fun handleRefreshTokenOnly(token: DecodedJWT) {
        token.resourceId.also { resourceId ->
            when (resourceId) {
                null -> {
                    appEventPublisher.publish(AccountEvent.AuthenticationFailed)
                }

                else -> {
                    appEventPublisher.publish(AccountEvent.AuthenticationSuccessful(accountId = token.id, resourceId = resourceId))
                }
            }
        }
    }
}

@ContributesBinding(AppScope::class, binding<@Connected AuthTokensListener>())
@SingleIn(AppScope::class)
class ConnectedAuthTokensListener(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    authTokenStore: AuthenticationTokensStore,
    appEventDispatcher: AppEventPublisher,
    private val tokenRefresher: AuthTokenRefresher,
) : AuthTokensListenerBase(
        coroutineScope,
        authTokenStore,
        appEventDispatcher,
    ) {
    override suspend fun handleRefreshTokenOnly(token: DecodedJWT) {
    }
}

package dev.timray.messager.services.account

import com.auth0.jwt.JWT
import com.auth0.jwt.interfaces.DecodedJWT
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.data.StoreLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.milliseconds

sealed interface AuthenticationTokens {
    object None : AuthenticationTokens

    sealed interface Some : AuthenticationTokens

    data class RefreshOnly(
        val refreshToken: DecodedJWT,
    ) : Some

    data class Both(
        val accessToken: DecodedJWT,
        val refreshToken: DecodedJWT,
    ) : Some
}

val AuthenticationTokens.Some.accountId: String
    get() =
        when (this) {
            is AuthenticationTokens.Both -> accessToken.id
            is AuthenticationTokens.RefreshOnly -> refreshToken.id
        }

val AuthenticationTokens.Some.resourceId: String
    get() =
        when (this) {
            is AuthenticationTokens.Both -> {
                accessToken.resourceId
                    ?: error("The user's resource id was not included in the access token.")
            }

            is AuthenticationTokens.RefreshOnly -> {
                refreshToken.resourceId
                    ?: error("The user's resource id was not included in the refresh token.")
            }
        }

@BindingContainer
@ContributesTo(AppScope::class)
object AuthenticationTokensStoreContributions {
    @Provides
    fun providesAccessTokenProvider(impl: AuthenticationTokensStore): AccessTokenProvider = impl

    @Provides
    fun providesBinaryAuthStateProvider(
        impl: AuthenticationTokensStore,
    ): BinaryAuthorizationStateProvider = impl
}

@Inject
@SingleIn(AppScope::class)
class AuthenticationTokensStore(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    private val store: RefreshTokenStore,
) : AccessTokenProvider,
    BinaryAuthorizationStateProvider,
    StoreLock {
    val accessTokenLock = Any()
    val syncLock = Any()

    @Volatile
    private var rawAccessToken: String? = null
        get() = synchronized(accessTokenLock) { field }
        set(value) = synchronized(accessTokenLock) { field = value }

    private var storeJob: Job? = null
    private val lock = Mutex()

    val authTokensFlow: Flow<AuthenticationTokens>
        field = MutableStateFlow<AuthenticationTokens>(AuthenticationTokens.None)

    val authTokens: AuthenticationTokens
        get() = synchronized(syncLock) { authTokensFlow.value }

    override val tokenFlow: Flow<String> =
        authTokensFlow.mapNotNull { tokens ->
            (tokens as? AuthenticationTokens.Both)?.accessToken?.token
        }

    override val tokenOrNull: String?
        get() = (authTokens as? AuthenticationTokens.Both)?.accessToken?.token

    /*override val remote: RemoteUserIds
        get() =
            when (val tokens = authTokens) {
                is AuthenticationTokens.Both -> {
                    Log.d("AuthTokensStore", "Found both auth tokens")
                    tokens.accessToken.resourceId?.let { id ->
                        RemoteUserIds.Content(resourceId = id)
                    } ?: RemoteUserIds.None
                }

                is AuthenticationTokens.RefreshOnly -> {
                    Log.d("AuthTokensStore", "Found refresh token only")
                    tokens.refreshToken.resourceId?.let { id ->
                        RemoteUserIds.Content(resourceId = id)
                    } ?: RemoteUserIds.None
                }

                else -> {
                    Log.d("AuthTokensStore", "Found no tokens.")
                    RemoteUserIds.None
                }
            }*/

    init {
        start()
    }

    fun start() {
        coroutineScope.launch { listenForRefreshTokens() }
    }

    fun stop() {
        storeJob?.cancel()
        storeJob = null
    }

    fun storeTokens(tokens: AuthenticationTokens) =
        synchronized(syncLock) {
            when (tokens) {
                is AuthenticationTokens.Both -> {
                    storeTokens(tokens.accessToken.token, tokens.refreshToken.token)
                }

                else -> {
                    clear()
                }
            }
        }

    fun storeTokens(
        rawAccessToken: String,
        rawRefreshToken: String,
    ) {
        this.rawAccessToken = rawAccessToken
        store.setToken(rawRefreshToken)
    }

    fun clear() {
        rawAccessToken = null
        coroutineScope.launch { store.removeToken() }
    }

    private suspend fun listenForRefreshTokens() {
        store.refreshTokenFlow.collect { token ->
            updateTokens { authTokens ->
                when (token) {
                    TokenResult.None -> {
                        AuthenticationTokens.None
                    }

                    is TokenResult.Found -> {
                        when (authTokens) {
                            is AuthenticationTokens.Both -> {
                                authTokens.copy(refreshToken = JWT.decode(token.rawToken))
                            }

                            AuthenticationTokens.None -> {
                                AuthenticationTokens.RefreshOnly(JWT.decode(token.rawToken))
                            }

                            is AuthenticationTokens.RefreshOnly -> {
                                rawAccessToken.let { raw ->
                                    if (raw == null) {
                                        authTokens.copy(refreshToken = JWT.decode(token.rawToken))
                                    } else {
                                        val decoded =
                                            JWT.decode(raw)
                                        AuthenticationTokens.Both(
                                            accessToken = decoded,
                                            refreshToken = authTokens.refreshToken,
                                        )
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

    override suspend fun wait() {
        store.refreshTokenFlow.first()
        delay(5.milliseconds)
    }

    override val binaryAuthorizationStateFlow: Flow<BinaryAuthorizationState>
        get() =
            authTokensFlow
                .map { tokens ->
                    when (tokens) {
                        AuthenticationTokens.None -> BinaryAuthorizationState.UNAUTHORIZED
                        is AuthenticationTokens.Some -> BinaryAuthorizationState.AUTHORIZED
                    }
                }

    override val binaryAuthorizationState: BinaryAuthorizationState
        get() =
            when (authTokensFlow.value) {
                AuthenticationTokens.None -> BinaryAuthorizationState.UNAUTHORIZED
                is AuthenticationTokens.Some -> BinaryAuthorizationState.AUTHORIZED
            }
}

suspend fun <T : AuthenticationTokens> AuthenticationTokensStore.runOnUpdate(
    klass: KClass<T>,
    predicate: (T) -> Boolean,
    block: suspend (T) -> Unit,
) {
    tokenFlow
        .filterIsInstance(klass)
        .filter { tokens -> predicate(tokens) }
        .onEach { tokens -> block(tokens) }
        .first()
}

suspend fun <T : AuthenticationTokens> AuthenticationTokensStore.runOnUpdate(
    klass: KClass<T>,
    block: suspend (T) -> Unit,
) = runOnUpdate(klass, predicate = { true }, block = block)

suspend inline fun <reified T : AuthenticationTokens> AuthenticationTokensStore.runOnUpdate(
    noinline predicate: (T) -> Boolean,
    noinline block: suspend (T) -> Unit,
) = runOnUpdate(klass = T::class, predicate = predicate, block = block)

suspend inline fun <reified T : AuthenticationTokens> AuthenticationTokensStore.runOnUpdate(
    noinline block: suspend (T) -> Unit,
) = runOnUpdate(T::class, predicate = { true }, block = block)

suspend fun <T : AuthenticationTokens> AuthenticationTokensStore.onEachUpdate(
    klass: KClass<T>,
    predicate: (T) -> Boolean,
    block: suspend (T) -> Unit,
) {
    coroutineScope {
        tokenFlow
            .filterIsInstance(klass)
            .filter { tokens -> predicate(tokens) }
            .onEach { tokens -> block(tokens) }
            .launchIn(this)
    }
}

suspend fun <T : AuthenticationTokens> AuthenticationTokensStore.onEachOnUpdate(
    klass: KClass<T>,
    block: suspend (T) -> Unit,
) = onEachUpdate(klass, predicate = { true }, block = block)

suspend inline fun <reified T : AuthenticationTokens> AuthenticationTokensStore.onEachOnUpdate(
    noinline predicate: (T) -> Boolean,
    noinline block: suspend (T) -> Unit,
) = runOnUpdate(klass = T::class, predicate = predicate, block = block)

suspend inline fun <reified T : AuthenticationTokens> AuthenticationTokensStore.onEachOnUpdate(
    noinline block: suspend (T) -> Unit,
) = onEachOnUpdate(predicate = { true }, block = block)

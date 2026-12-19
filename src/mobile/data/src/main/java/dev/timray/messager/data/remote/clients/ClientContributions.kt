package dev.timray.messager.data.remote.clients

import dev.timray.messager.data.remote.mappings.toBearerTokens
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.account.AuthTokenRefresher
import dev.timray.messager.services.account.AuthenticationTokens
import dev.timray.messager.services.account.AuthenticationTokensStore
import dev.timray.messager.services.data.serialization.messageRJson
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.Qualifier
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PublicHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecureHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseApiUrl

@Qualifier
annotation class TokenRefreshClient

@BindingContainer
@ContributesTo(AppScope::class)
object ClientBindings {
    @SingleIn(AppScope::class)
    @Provides
    fun providesSecureClient(
        @AppCoroutineScope coroutineScope: CoroutineScope,
        tokenStore: AuthenticationTokensStore,
        clientIdStore: ClientIdStore,
        tokenRefresher: Lazy<AuthTokenRefresher>,
    ): HttpClient {
        val client =
            HttpClient(OkHttp) {
                defaultRequest {
                    url()

                    if (clientIdStore.isLoaded) {
                        headers {
                            append("Client-Id", clientIdStore.clientId)
                        }
                    }
                }

                HttpResponseValidator {
                    validateResponse { response ->
                        when (response.status.value) {
                            401 -> {
                                coroutineScope.launch {
                                }
                            }
                        }
                    }
                }

                install(Logging) {
                    logger = Logger.DEFAULT
                    level = LogLevel.HEADERS
                }

                install(ContentNegotiation) {
                    json(messageRJson)
                }

                install(Auth) {
                    bearer {
                        cacheTokens = false

                        loadTokens {
                            tokenStore.authTokens.toBearerTokens()
                        }
                    }
                }
            }

        client.plugin(HttpSend).intercept { request ->
            val firstCall = execute(request)

            when (firstCall.response.status.value) {
                401 -> {
                    if (request.url.pathSegments.contains("action:refresh")) {
                        tokenStore.clear()
                        return@intercept firstCall
                    }

                    when (val result = tokenRefresher.value.refreshTokens()) {
                        is AuthenticationTokens.Both -> {
                            request.headers.append(
                                name = "Authorization",
                                value = "Bearer ${result.accessToken.token}",
                            )

                            execute(request)
                        }

                        else -> {
                            return@intercept firstCall
                        }
                    }
                }

                else -> {
                    firstCall
                }
            }
        }

        return client
    }
}

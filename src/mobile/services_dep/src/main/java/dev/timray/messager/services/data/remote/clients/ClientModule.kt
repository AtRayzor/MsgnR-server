package dev.timray.messager.services.data.remote.clients

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.services.account.AuthenticationTokensStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PublicHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecureHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseApiUrl

@Module
@InstallIn(SingletonComponent::class)
object ClientModule {
    @PublicHttpClient
    @Singleton
    @Provides
    fun providesPublicHttpClient() =
        HttpClient(OkHttp) {
            defaultRequest {
                url()
            }

            install(Logging)

            install(ContentNegotiation) {
                json(messageRJson)
            }
        }

    @SecureHttpClient
    @Singleton
    @Provides
    fun providesSecureClient(tokenStore: AuthenticationTokensStore): HttpClient {
        val client =
            HttpClient(OkHttp) {
                defaultRequest {
                    url()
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

        return client
    }
}

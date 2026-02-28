package dev.timray.messager.di

import com.google.gson.Gson
import com.launchdarkly.eventsource.ConnectStrategy
import com.launchdarkly.eventsource.ErrorStrategy
import com.launchdarkly.eventsource.EventSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.app.AccountState
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.connections.ServerSentEventClient
import dev.timray.messager.services.UserManager
import okhttp3.OkHttpClient
import java.net.URL
import java.util.concurrent.TimeUnit

const val APP_BASE_URL = "http://10.0.2.2:5050/"
const val API_BASE_URL = APP_BASE_URL + "api/v1/"
const val SSE_ENDPOINT_URL = API_BASE_URL + "accounts/messages/events"
const val HUB_CONNECTION_URL = APP_BASE_URL + "hub"

@Module
@InstallIn(ViewModelComponent::class)
object MessageRViewModelScopedModule {
    @ViewModelScoped
    @Provides
    fun providesOkHttpEventSource(okHttpClient: OkHttpClient): EventSource {
        val url = URL(SSE_ENDPOINT_URL)
        val connectStrategy = ConnectStrategy.http(url)
        connectStrategy
            .header("Content-Type", "text/event-stream")
            .httpClient(okHttpClient)
        val errorStrategy = ErrorStrategy.continueWithMaxAttempts(5)
        return EventSource.Builder(connectStrategy)
            .retryDelay(5, TimeUnit.SECONDS)
            .errorStrategy(errorStrategy)
            .build()
    }

    @ViewModelScoped
    @Provides
    fun providesSeeClient(eventSource: EventSource, gson: Gson) =
        ServerSentEventClient(eventSource, gson)

}
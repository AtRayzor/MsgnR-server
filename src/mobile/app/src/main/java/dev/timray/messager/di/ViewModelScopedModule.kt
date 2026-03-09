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
import dev.timray.messager.sseEndpointUrl
import okhttp3.OkHttpClient
import java.net.URL
import java.util.concurrent.TimeUnit


@Module
@InstallIn(ViewModelComponent::class)
object MessageRViewModelScopedModule {
    @ViewModelScoped
    @Provides
    fun providesOkHttpEventSource(okHttpClient: OkHttpClient): EventSource {
        val url = URL(sseEndpointUrl)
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
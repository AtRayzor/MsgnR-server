package dev.timray.messager.di

import com.launchdarkly.eventsource.ConnectStrategy
import com.launchdarkly.eventsource.ErrorStrategy
import com.launchdarkly.eventsource.EventSource
import com.launchdarkly.eventsource.RetryDelayStrategy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.BuildConfig
import okhttp3.OkHttpClient
import java.net.URL
import java.util.concurrent.TimeUnit

@Module
@InstallIn(ViewModelComponent::class)
object MessageRViewModelScopedModule {
    @ViewModelScoped
    @Provides
    fun providesOkHttpEventSource(okHttpClient: OkHttpClient): EventSource {
        val url = URL(BuildConfig.SSE_URL)
        val connectStrategy = ConnectStrategy.http(url)
        connectStrategy
            .header("Content-Type", "text/event-stream")
            .httpClient(okHttpClient)
        val errorStrategy = ErrorStrategy.continueWithMaxAttempts(5)
        return EventSource
            .Builder(connectStrategy)
            .errorStrategy(errorStrategy)
            .build()
    }
}

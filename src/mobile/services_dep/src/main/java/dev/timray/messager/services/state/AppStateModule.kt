package dev.timray.messager.services.state

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppStateModule {
    @Binds
    abstract fun bindsAppEventDispatcher(impl: AppEventExchange): AppEventDispatcher

    @Binds
    abstract fun bindsAppEventSource(impl: AppEventExchange): AppEventSource
}

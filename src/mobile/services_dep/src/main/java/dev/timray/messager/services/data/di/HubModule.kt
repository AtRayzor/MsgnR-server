package dev.timray.messager.services.data.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.services.data.connections.HubConnectionManagerFactory
import dev.timray.messager.services.data.connections.HubConnectionManagerFactoryImpl

@Module
@InstallIn(SingletonComponent::class)
internal interface HubModule {
    fun bindsHubConnectionManagerFactory(impl: HubConnectionManagerFactoryImpl): HubConnectionManagerFactory
}

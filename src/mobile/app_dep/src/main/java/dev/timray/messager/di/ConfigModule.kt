package dev.timray.messager.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.BuildConfig
import dev.timray.messager.core.config.NetworkAddresses

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {
    @ApplicationId
    @Provides
    fun providesApplicationId(): String = BuildConfig.APPLICATION_ID

    @Provides
    fun providesNetworkAddresses() =
        NetworkAddresses(
            apiUrl = BuildConfig.API_URL,
            hubUrl = BuildConfig.HUB_URL,
            imageUrl = BuildConfig.IMAGE_URL,
        )
}

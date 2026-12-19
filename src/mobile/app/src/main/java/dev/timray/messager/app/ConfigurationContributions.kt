package dev.timray.messager.app

import dev.timray.messager.BuildConfig
import dev.timray.messager.core.config.NetworkAddresses
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object ConfigurationContributions {
    @Provides
    fun providesNetworkAddresses(): NetworkAddresses =
        NetworkAddresses(
            apiUrl = BuildConfig.API_URL,
            hubUrl = BuildConfig.HUB_URL,
            imageUrl = BuildConfig.IMAGE_URL,
        )
}

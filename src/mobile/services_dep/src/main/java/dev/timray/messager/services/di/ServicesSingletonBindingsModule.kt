package dev.timray.messager.services.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.timray.messager.services.account.AccessTokenProvider
import dev.timray.messager.services.account.AccountEventDispatcher
import dev.timray.messager.services.account.AccountEventExchange
import dev.timray.messager.services.account.AccountEventSource
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.account.AccountStateStore
import dev.timray.messager.services.account.CoreAccessTokenProvider
import dev.timray.messager.services.connection.ConnectionStateStore
import dev.timray.messager.services.connection.NetworkEventDispatcher
import dev.timray.messager.services.connection.NetworkEventExchange
import dev.timray.messager.services.connection.NetworkEventSource
import dev.timray.messager.services.notification.NotificationRequestDispatcher
import dev.timray.messager.services.notification.NotificationRequestExchange
import dev.timray.messager.services.notification.NotificationRequestSource
import dev.timray.messager.services.state.AppStateStore
import dev.timray.messager.services.state.AppStateTransitionAction
import dev.timray.messager.services.state.ConnectionStateEntryActions
import dev.timray.messager.services.state.ConnectionStateExitActions
import dev.timray.messager.services.state.OnEntry
import dev.timray.messager.services.state.OnExit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ServicesSingletonBindingsModule {
    @Singleton
    @Binds
    abstract fun bindsToAccountStateProvider(impl: AccountStateStore): AccountStateProvider

    /*@Singleton
    @Binds
    abstract fun bindsToAuthorizationHandler(impl: ConnectedAccountManager): AuthorizationHandler*/

    @Singleton
    @Binds
    abstract fun bindsAuthenticationDispatcher(impl: AccountEventExchange): AccountEventDispatcher

    @Singleton
    @Binds
    abstract fun bindsAuthenticationSource(impl: AccountEventExchange): AccountEventSource

    @Singleton
    @Binds
    abstract fun bindsNetworkEventDispatcher(impl: NetworkEventExchange): NetworkEventDispatcher

    @Singleton
    @Binds
    abstract fun bindsNetworkEventSource(impl: NetworkEventExchange): NetworkEventSource

    @Singleton
    @Binds
    abstract fun bindsConnectionStateStore(impl: AppStateStore): ConnectionStateStore

    @OnEntry
    @Binds
    @IntoSet
    abstract fun bindsConnectionStateEntryActions(impl: ConnectionStateEntryActions): AppStateTransitionAction

    @OnExit
    @Binds
    @IntoSet
    abstract fun bindsConnectionStateExitActions(impl: ConnectionStateExitActions): AppStateTransitionAction

    @Singleton
    @Binds
    abstract fun bindsNotificationRequestDispatcher(impl: NotificationRequestExchange): NotificationRequestDispatcher

    @Singleton
    @Binds
    abstract fun bindsNotificationRequestSource(impl: NotificationRequestSource): NotificationRequestSource

    @Binds
    abstract fun bindsAccessTokenProvider(impl: CoreAccessTokenProvider): AccessTokenProvider
}

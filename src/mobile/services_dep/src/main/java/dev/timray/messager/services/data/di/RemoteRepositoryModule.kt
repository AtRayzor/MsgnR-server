package dev.timray.messager.services.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.services.data.remote.repositories.RemoteAccountRepository
import dev.timray.messager.services.data.remote.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.data.remote.repositories.RemoteConversationRepository
import dev.timray.messager.services.data.remote.repositories.RemoteMessagesRepository
import dev.timray.messager.services.data.remote.repositories.RemoteUtilityRepository
import dev.timray.messager.services.data.repositories.RemoteAccountRepositoryImpl
import dev.timray.messager.services.data.repositories.RemoteAddressBookRepositoryImpl
import dev.timray.messager.services.data.repositories.RemoteConversationRepositoryImpl
import dev.timray.messager.services.data.repositories.RemoteMessagesRepositoryImpl
import dev.timray.messager.services.data.repositories.RemoteTokensRepositoryImpl
import dev.timray.messager.services.data.repositories.RemoteUtilityRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
internal interface RemoteRepositoryModule {
    @Binds
    fun bindsRemoteAccountRepository(impl: RemoteAccountRepositoryImpl): RemoteAccountRepository

    @Binds
    fun bindsRemoteAddressBookRepository(impl: RemoteAddressBookRepositoryImpl): RemoteAddressBookRepository

    @Binds
    fun bindsRemoteConversationRepository(impl: RemoteConversationRepositoryImpl): RemoteConversationRepository

    @Binds
    fun bindsRemoteMessagesRepository(impl: RemoteMessagesRepositoryImpl): RemoteMessagesRepository

    @Binds
    fun bindsRemoteTokensRepository(impl: RemoteTokensRepositoryImpl): RemoteTokensRepositoryImpl

    @Binds
    fun bindsRemoteUtilityRepository(impl: RemoteUtilityRepositoryImpl): RemoteUtilityRepository
}

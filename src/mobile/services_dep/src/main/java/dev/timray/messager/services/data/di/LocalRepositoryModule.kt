package dev.timray.messager.services.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.data.local.repositories.LocalAddressBookRepositoryImpl
import dev.timray.messager.data.repositories.LocalConversationRepositoryImpl
import dev.timray.messager.data.repositories.LocalMessagesRepositoryImpl
import dev.timray.messager.data.repositories.LocalUserRepositoryImpl
import dev.timray.messager.services.data.local.repositories.LocalAddressBookRepository
import dev.timray.messager.services.data.local.repositories.LocalConversationRepository
import dev.timray.messager.services.data.repositories.LocalMessagesRepository
import dev.timray.messager.services.data.repositories.LocalUserRepository

@Module
@InstallIn(SingletonComponent::class)
internal interface LocalRepositoryModule {
    @Binds
    fun bindLocalAddressBookRepository(impl: LocalAddressBookRepositoryImpl): LocalAddressBookRepository

    @Binds
    fun bindLocalConversationRepository(impl: LocalConversationRepositoryImpl): LocalConversationRepository

    @Binds
    fun bindLocalMessagesRepository(impl: LocalMessagesRepositoryImpl): LocalMessagesRepository

    @Binds
    fun bindLocalUserRepository(impl: LocalUserRepositoryImpl): LocalUserRepository
}

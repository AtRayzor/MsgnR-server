package dev.timray.messager.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.data.services.AddressBookApiService
import dev.timray.messager.data.services.AuthApiService
import dev.timray.messager.data.services.ConversationsApiService
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiServicesModule {
    @Singleton
    @Provides
    fun providesAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Singleton
    @Provides
    fun providesConversationsApiService(retrofit: Retrofit): ConversationsApiService =
        retrofit.create(ConversationsApiService::class.java)

    @Singleton
    @Provides
    fun providesAddressBookApiService(retrofit: Retrofit): AddressBookApiService =
        retrofit.create(AddressBookApiService::class.java)
}
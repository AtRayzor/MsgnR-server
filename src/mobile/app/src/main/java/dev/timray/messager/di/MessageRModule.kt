package dev.timray.messager.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.data.repositories.UserRepository
import javax.inject.Singleton

@Module
@InstallIn(ViewModelComponent::class)
class MessageRModule {

    @Provides
    @ViewModelScoped
    fun provideUserRepository(): UserRepository {
        return UserRepository()
    }
}
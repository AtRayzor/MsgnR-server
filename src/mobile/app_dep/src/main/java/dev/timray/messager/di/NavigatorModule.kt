package dev.timray.messager.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier


@Qualifier
annotation class PublicNavigator


@Module
@InstallIn(SingletonComponent::class)
object NavigatorModule {

}
package dev.timray.messager.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ViewModelLifecycle
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.utils.newCoroutineScope
import dev.timray.messager.utils.newSupervisorCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object QualifiedDependenciesModule {
    @Singleton
    @Provides
    @DefaultCoroutineDispatcher
    fun providesDefaultCoroutineDispatcher() = Dispatchers.Default

    @Singleton
    @Provides
    @IOCoroutineDispatcher
    fun providesIOCoroutineDispatcher() = Dispatchers.IO

    @Singleton
    @Provides
    @MainCoroutineDispatcher
    fun providesMainCoroutineDispatcher() = Dispatchers.Main

    @Singleton
    @Provides
    @AppCoroutineScope
    fun providesAppCoroutineScope(
        @DefaultCoroutineDispatcher dispatcher: CoroutineDispatcher,
    ) = CoroutineScope(dispatcher)
}

@Module
@InstallIn(ViewModelComponent::class)
object QualifiedViewModelScopedDependenciesModule {
    @Singleton
    @Provides
    @AppCoroutineScope
    fun providesAppCoroutineScope(
        viewModelLifecycle: ViewModelLifecycle,
        @AppCoroutineScope appCoroutineScope: CoroutineScope,
        @DefaultCoroutineDispatcher dispatcher: CoroutineDispatcher,
    ): CoroutineScope {
        val scope = appCoroutineScope.newSupervisorCoroutineScope(dispatcher)

        viewModelLifecycle.addOnClearedListener {
            scope.cancel()
        }

        return scope
    }
}

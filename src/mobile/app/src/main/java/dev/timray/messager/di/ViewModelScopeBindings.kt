package dev.timray.messager.di

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import dev.timray.messager.app.ViewModelLifecycle
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

@BindingContainer
@ContributesTo(ViewModelScope::class)
object ViewModelScopeBindings {
    @Provides
    fun savedStateHandle(extras: CreationExtras): SavedStateHandle = extras.createSavedStateHandle()

    @Provides
    @ViewModelMainCoroutineScope
    @SingleIn(ViewModelScope::class)
    fun providesMainViewModelCoroutineScope(
        appCoroutineScopeProvider: AppCoroutineScopeProvider,
        @MainCoroutineDispatcher dispatcher: CoroutineDispatcher,
        lifecycle: ViewModelLifecycle,
    ): CoroutineScope {
        val scope =
            appCoroutineScopeProvider.scope.newCoroutineScope(
                SupervisorJob() + dispatcher + exceptionHandlerFactory(),
            )
        lifecycle.addOnClearedListener {
            scope.cancel()
        }

        return scope
    }

    @Provides
    @ViewModelDefaultCoroutineScope
    @SingleIn(ViewModelScope::class)
    fun providesDefaultViewModelCoroutineScope(
        @ViewModelMainCoroutineScope scope: CoroutineScope,
        @DefaultCoroutineDispatcher dispatcher: CoroutineDispatcher,
    ): CoroutineScope = scope.newCoroutineScope(dispatcher)
}

private fun exceptionHandlerFactory() =
    CoroutineExceptionHandler { _, throwable ->
        Log.e(
            "ViewModelCoroutineScope",
            "An unhandled exception was intercepted by the main Coroutine scope.",
            throwable,
        )
    }

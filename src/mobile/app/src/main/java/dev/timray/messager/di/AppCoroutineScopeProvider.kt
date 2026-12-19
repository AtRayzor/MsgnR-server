package dev.timray.messager.di

import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

data class AppCoroutineScopeProvider(
    val scope: CoroutineScope,
) {
    companion object {
        fun create(): AppCoroutineScopeProvider =
            AppCoroutineScopeProvider(scope = createAppCoroutineScope())
    }
}

private fun createAppCoroutineScope() =
    CoroutineScope(
        SupervisorJob() + Dispatchers.Default + appCoroutineScopeExceptionHandlerFactory(),
    )

private fun appCoroutineScopeExceptionHandlerFactory() =
    CoroutineExceptionHandler { _, throwable ->
        Log.e(
            "AppCoroutineScope",
            "An unhandled exception was intercepted bt the app Coroutine scope.",
            throwable,
        )
    }

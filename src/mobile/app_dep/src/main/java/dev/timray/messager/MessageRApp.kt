package dev.timray.messager

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.work.Configuration
import androidx.work.WorkerFactory
import dagger.hilt.android.HiltAndroidApp
import dev.timray.messager.app.StateUpdateService
import dev.timray.messager.di.AppCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import javax.inject.Inject

@HiltAndroidApp
class MessageRApp :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var workerFactory: WorkerFactory

    @Inject
    @AppCoroutineScope
    lateinit var appCoroutineScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        val intent = Intent(this, StateUpdateService::class.java)
        ContextCompat.startForegroundService(this, intent)
    }

    override fun onTerminate() {
        super.onTerminate()
        appCoroutineScope.cancel()
    }

    override val workManagerConfiguration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(workerFactory)
                .build()
}

package dev.timray.messager

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.work.Configuration
import dev.timray.messager.di.AppCoroutineScopeProvider
import dev.timray.messager.di.AppGraph
import dev.timray.messager.services.NotificationService
import dev.zacsweers.metro.createGraphFactory
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.android.MetroApplication
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class MessageRApp :
    Application(),
    Configuration.Provider,
    MetroApplication {
    val appCoroutineScopeProvider by lazy { AppCoroutineScopeProvider.create() }
    val dependencyGraph: AppGraph by lazy {
        createGraphFactory<AppGraph.Factory>()
            .create(this, appCoroutineScopeProvider)
            .apply {
                Log.d("Metro", "Activities in graph: ${activityProviders.keys}")
            }
    }

    override val appComponentProviders: MetroAppComponentProviders
        get() = dependencyGraph

    override fun onCreate() {
        super.onCreate()

        // val intent = Intent(this, StateUpdateService::class.java)
        // ContextCompat.startForegroundService(this, intent)
        NotificationService.createNotificationChannel()
        dependencyGraph.serviceStarter.run()
    }

    override fun attachBaseContext(base: Context?) {
        System.setProperty("kotlinx.coroutines.debug", "on")
        super.attachBaseContext(base)
    }

    override fun onTerminate() {
        super.onTerminate()
        appCoroutineScopeProvider.scope.cancel()
    }

    override val workManagerConfiguration =
        Configuration
            .Builder()
            .setWorkerFactory(dependencyGraph.workerFactory)
            .build()
}

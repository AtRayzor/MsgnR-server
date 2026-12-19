package dev.timray.messager.di

import android.app.Application
import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import dev.timray.messager.services.ServiceStarter
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.workers.MetroWorkerFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.CloseableGraph
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.ExperimentalMetroApi
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Multibinds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import kotlin.reflect.KClass

@OptIn(ExperimentalMetroApi::class)
@DependencyGraph(AppScope::class)
interface AppGraph :
    MetroAppComponentProviders,
    CloseableGraph {
    val appStateProvider: AppStateProvider

    @Provides
    fun providesContext(app: Application): Context = app

    @Provides
    fun providesWorkManager(app: Context): WorkManager = WorkManager.getInstance(app)

    @Multibinds
    val workerProviders:
        Map<KClass<out ListenableWorker>, () -> MetroWorkerFactory.WorkerInstanceFactory<*>>

    val viewModelGraphFactory: ViewModelGraphExtension.Factory

    val serviceStarter: ServiceStarter

    val workerFactory: WorkerFactory

    @DependencyGraph.Factory
    interface Factory {
        fun create(
            @Provides app: Application,
            @Provides scopeProvider: AppCoroutineScopeProvider,
        ): AppGraph
    }
}

@GraphExtension(ConnectedScope::class)
interface ConnectedGraph {
    @GraphExtension.Factory
    interface Factory {
        fun createConnectedGraph(): ConnectedGraph
    }
}

@GraphExtension(ConnectedScope::class)
interface DisconnectedGraph {
    @GraphExtension.Factory
    interface Factory {
        fun createDisconnectedGraph(): ConnectedGraph
    }
}

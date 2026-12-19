package dev.timray.messager.services.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.timray.messager.services.sync.DownloadSynchronizer
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive

@AssistedInject
class RemoteSourceSyncWorker(
    appContext: Context,
    @Assisted params: WorkerParameters,
    private val synchronizers: Set<DownloadSynchronizer>,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        coroutineScope {
            synchronizers.forEach { synchronizer ->
                runCatching {
                    synchronizer.execute()
                }.onFailure { tr ->
                    if (tr is CancellationException) {
                        ensureActive()
                    }
                }
            }
        }

        return Result.success()
    }

    @WorkerKey(RemoteSourceSyncWorker::class)
    @ContributesIntoMap(
        AppScope::class,
        binding = binding<MetroWorkerFactory.WorkerInstanceFactory<*>>(),
    )
    @AssistedFactory
    abstract class Factory : MetroWorkerFactory.WorkerInstanceFactory<RemoteSourceSyncWorker>
}

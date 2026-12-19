package dev.timray.messager.services.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.timray.messager.services.remote.data.repositories.RemoteSyncRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.sync.toSyncCommand
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@AssistedInject
class SyncWorker(
    appContext: Context,
    @Assisted params: WorkerParameters,
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    private val localRepository: LocalOutboxRepository,
    private val remoteRepository: RemoteSyncRepository,
) : CoroutineWorker(
        appContext,
        params,
    ) {
    override suspend fun doWork(): Result =
        withContext(dispatcher) {
            try {
                localRepository
                    .getSyncBatch()
                    .forEach { item ->
                        when (val result = remoteRepository.sync(item.toSyncCommand())) {
                            is RepositoryResponse.Error -> {}

                            is RepositoryResponse.Success -> {
                                localRepository.markAsSynced(item.id)
                            }
                        }
                    }

                return@withContext Result.success()
            } catch (tr: Throwable) {
                if (tr is CancellationException) {
                    ensureActive()
                }
                Log.e("SyncWorker", "The following exception caused the SyncWorker to fail.", tr)

                return@withContext Result.failure()
            }
        }

    @WorkerKey(SyncWorker::class)
    @ContributesIntoMap(
        AppScope::class,
        binding = binding<MetroWorkerFactory.WorkerInstanceFactory<*>>(),
    )
    @AssistedFactory
    abstract class Factory : MetroWorkerFactory.WorkerInstanceFactory<SyncWorker>
}

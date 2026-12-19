package dev.timray.messager.services.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.timray.messager.services.account.AccountDataLoader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding

@AssistedInject
class UpdateUserAccountWorker(
    appContext: Context,
    @Assisted params: WorkerParameters,
    private val loader: AccountDataLoader,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        loader.loadUpdated()

        return Result.success()
    }

    @WorkerKey(UpdateUserAccountWorker::class)
    @ContributesIntoMap(AppScope::class, binding = binding<MetroWorkerFactory.WorkerInstanceFactory<*>>())
    @AssistedFactory
    abstract class Factory : MetroWorkerFactory.WorkerInstanceFactory<UpdateUserAccountWorker>
}

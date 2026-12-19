package dev.timray.messager.services.workers

import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkQuery
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.local.data.SyncEntityType
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toJavaDuration

@Inject
@SingleIn(AppScope::class)
class WorkScheduler(
    @AppCoroutineScope private val scope: CoroutineScope,
    private val workManager: WorkManager,
) {
    private val workInfoFlow =
        workManager.getWorkInfosFlow(
            WorkQuery.fromUniqueWorkNames(
                createRemoteSyncUniqueName(SyncEntityType.CONTACT),
            ),
        )

    init {
        scope.launch {
            workInfoFlow.collect { infoList ->
                infoList.forEach { info ->
                    Log.d(
                        "WorkScheduler",
                        "The worker '${info.workerClassName}' is in state '${info.state}'.",
                    )
                }
            }
        }
    }

    fun scheduleSync() {
        workManager.enqueueUniqueWork(
            SYNC_FROM_LOCAL_DB,
            existingWorkPolicy = ExistingWorkPolicy.REPLACE,
            request = OneTimeWorkRequest.from(SyncWorker::class.java),
        )
    }

    fun scheduleRemoteSyncWorkers() {
        schedulePeriodicRemoteForEntityTypeSync<RemoteSourceSyncWorker>(SyncEntityType.CONTACT)
    }

    private inline fun <reified W : ListenableWorker> schedulePeriodicRemoteForEntityTypeSync(
        entityType: SyncEntityType,
    ) {
        workManager.enqueueUniquePeriodicWork(
            createRemoteSyncUniqueName(entityType),
            existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request = createPeriodicWorkRequest<W>(),
        )
    }

    private inline fun <reified W : ListenableWorker> createPeriodicWorkRequest() =
        Constraints
            .Builder()
            .build()
            .let { constraints ->
                PeriodicWorkRequestBuilder<W>(
                    repeatInterval = 15.minutes.toJavaDuration(),
                ).setConstraints(constraints)
                    .build()
            }

    private companion object {
        fun createRemoteSyncUniqueName(entityType: SyncEntityType) = "SYNC_FROM_REMOTE_SOURCE"

        const val SYNC_FROM_LOCAL_DB = "SYNC_FROM_LOCAL_SOURCE"
    }
}

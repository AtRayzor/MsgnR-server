package dev.timray.messager.services.tasks

import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.services.sync.DownloadSynchronizer
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class DownloadSyncTask(
    synchronizers: Set<DownloadSynchronizer>,
) : PeriodicTask {
    override val interval: Duration = 15.minutes

    private val syncGroups =
        synchronizers
            .groupBy { synchronizer -> synchronizer.order }
            .toSortedMap()
            .values
            .toList()

    context(context: ConditionalTaskContext)
    override suspend fun run() =
        supervisorScope {
            syncGroups.forEach { group ->
                ensureActive()
                group.forEach { synchronizer ->
                    ensureActive()
                    launch {
                        runCatching {
                            synchronizer.execute()
                        }.onFailure { tr ->
                            if (tr is CancellationException) {
                                ensureActive()
                            }
                        }
                    }
                }
            }
        }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state.connection is ConnectionState.ServerAvailable &&
            context.state.account is AccountState.Authorized
}

package dev.timray.messager.services.tasks

import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.services.sync.UploadSynchronizer
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class OutboxListenerTask(
    private val uploadSynchronizerMap: Map<SyncEntityType, UploadSynchronizer>,
    private val localOutboxRepository: LocalOutboxRepository,
) : ConditionalBackgroundTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        localOutboxRepository
            .getEntityTypesWithChangesAsFlow()
            .collect { entityTypes ->
                entityTypes.forEach { type ->
                    coroutineScope {
                        uploadSynchronizerMap[type]
                            ?.also { synchronizer ->
                                launch { synchronizer.execute() }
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

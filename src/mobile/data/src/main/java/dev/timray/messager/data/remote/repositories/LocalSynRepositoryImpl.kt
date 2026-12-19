package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.local.db.Database
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.repositories.LocalSyncRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Clock

@Inject
@ContributesBinding(AppScope::class)
class LocalSynRepositoryImpl(
    private val database: Database,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LocalSyncRepository {
    override suspend fun updateLastRemoteSyncTime(entityType: SyncEntityType) {
        withContext(ioDispatcher) {
            database.transaction {
                database.syncMetadataQueries.updateRemoteSyncTime(
                    syncedAt = Clock.System.now().toEpochMilliseconds(),
                    entityType,
                )
            }
        }
    }

    override suspend fun queryLastRemoteSourcedSyncTime(entityType: SyncEntityType): Long? =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                database.syncMetadataQueries
                    .queryLastRemoteSyncTimeByEntityType(
                        entityType,
                    ).executeAsOneOrNull()
                    ?.lastRemoteSync
            }
        }
}

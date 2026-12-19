package dev.timray.messager.data.local.repositories

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import dev.timray.messager.data.local.db.Database
import dev.timray.messager.data.local.mappings.toDTO
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalOutboxItemDto
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withContext
import kotlin.time.Clock

@Inject
@ContributesBinding(AppScope::class, binding = binding<LocalOutboxRepository>())
class LocalOutboxRepositoryImpl(
    private val database: Database,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LocalOutboxRepository {
    context(scope: CoroutineScope)
    override fun hasChangesTick(): Flow<Unit> =
        database
            .syncOutboxQueries
            .queryHasChanges(5L)
            .asFlow()
            .mapToOneOrNull(ioDispatcher)
            .distinctUntilChanged()
            .mapNotNull { res ->
                res ?: return@mapNotNull null
                Unit
            }

    override suspend fun getSyncBatch(): List<LocalOutboxItemDto> =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                database.syncOutboxQueries
                    .queryBatch(maxRetries = 5L)
                    .executeAsList()
                    .map { item -> item.toDTO() }
            }
        }

    override suspend fun getSyncBatch(entityType: SyncEntityType): List<LocalOutboxItemDto> =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                database.syncOutboxQueries.queryBatch(5L).executeAsList().map { item ->
                    item.toDTO()
                }
            }
        }

    override suspend fun getEntityTypesWithChangesAsFlow(): Flow<List<SyncEntityType>> =
        database
            .syncOutboxQueries
            .queryTypesWithChanges(5L)
            .asFlow()
            .mapToList(ioDispatcher)
            .distinctUntilChanged()

    override suspend fun addToOutbox(dto: LocalOutboxItemDto) {
        TODO("Not yet implemented")
    }

    override suspend fun markAsSynced(id: Long) {
        withContext(ioDispatcher) {
            database.transaction {
                database.syncOutboxQueries.updateSyncedAt(
                    Clock.System.now().toEpochMilliseconds(),
                    id,
                )
            }
        }
    }
}

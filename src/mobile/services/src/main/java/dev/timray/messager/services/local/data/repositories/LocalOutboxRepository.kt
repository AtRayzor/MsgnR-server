package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalOutboxItemDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface LocalOutboxRepository {
    context(scope: CoroutineScope)
    fun hasChangesTick(): Flow<Unit>

    suspend fun getSyncBatch(): List<LocalOutboxItemDto>

    suspend fun getSyncBatch(entityType: SyncEntityType): List<LocalOutboxItemDto>

    suspend fun getEntityTypesWithChangesAsFlow(): Flow<List<SyncEntityType>>

    suspend fun addToOutbox(dto: LocalOutboxItemDto)

    suspend fun markAsSynced(id: Long)
}

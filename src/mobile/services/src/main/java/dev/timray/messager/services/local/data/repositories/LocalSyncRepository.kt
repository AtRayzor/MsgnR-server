package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.services.local.data.SyncEntityType

interface LocalSyncRepository {
    suspend fun updateLastRemoteSyncTime(entityType: SyncEntityType)

    suspend fun queryLastRemoteSourcedSyncTime(entityType: SyncEntityType): Long?
}

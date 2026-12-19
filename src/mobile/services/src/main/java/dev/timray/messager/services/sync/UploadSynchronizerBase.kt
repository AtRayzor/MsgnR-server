package dev.timray.messager.services.sync

import android.util.Log
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalOutboxItemDto
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.timray.messager.services.remote.data.repositories.RemoteSyncRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse

abstract class UploadSynchronizerBase(
    private val entityType: SyncEntityType,
    private val localRepository: LocalOutboxRepository,
    private val remoteSynRepository: RemoteSyncRepository,
) : UploadSynchronizer {
    override suspend fun execute() {
        localRepository
            .getSyncBatch(entityType)
            .forEach { item ->
                syncMessage(item)
            }
    }

    private suspend fun syncMessage(item: LocalOutboxItemDto) {
        when (val response = remoteSynRepository.sync(item.toSyncCommand())) {
            is RepositoryResponse.Error -> {
                Log.e(
                    "UploadSynchronizer",
                    "Synchronization failed for an item of entity type $entityType.",
                )
            }

            is RepositoryResponse.Success -> {
                localRepository.markAsSynced(item.id)
            }
        }
    }
}

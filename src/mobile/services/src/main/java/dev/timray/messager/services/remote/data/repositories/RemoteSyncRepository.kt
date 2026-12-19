package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.services.remote.data.dtos.SyncCommandDto

interface RemoteSyncRepository {
    suspend fun sync(dto: SyncCommandDto): RepositoryResponse<Unit>
}

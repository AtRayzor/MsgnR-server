package dev.timray.messager.services.remote.data.repositories

interface RemoteUtilityRepository {
    suspend fun checkConnection(): RepositoryResponse<Unit>
}

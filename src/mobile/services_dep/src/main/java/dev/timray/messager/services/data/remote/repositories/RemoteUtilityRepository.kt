package dev.timray.messager.services.data.remote.repositories

interface RemoteUtilityRepository {
    suspend fun checkConnection(): RepositoryResponse<Unit, RepositoryError>
}

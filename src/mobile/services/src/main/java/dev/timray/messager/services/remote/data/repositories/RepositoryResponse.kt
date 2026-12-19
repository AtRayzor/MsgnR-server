package dev.timray.messager.services.remote.data.repositories

sealed class RepositoryResponse<T> {
    data class Success<T>(
        val data: T,
    ) : RepositoryResponse<T>()

    data class Error<T>(
        val error: RepositoryError,
    ) : RepositoryResponse<T>()
}

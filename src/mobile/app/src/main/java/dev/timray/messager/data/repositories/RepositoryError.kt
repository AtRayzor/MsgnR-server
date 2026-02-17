package dev.timray.messager.data.repositories

sealed interface RepositoryError

sealed class NetworkError : RepositoryError {
    object NoConnection : NetworkError()
    object Timeout : NetworkError()
    data class ServerError(val code: Int, val message: String) : NetworkError()
}

sealed class LocalStorageError : RepositoryError {
    object NoStoragePermission : LocalStorageError()
    object NoStorageSpace : LocalStorageError()
    object NoStorage : LocalStorageError()
}

data class UnknownError(val message: String) : RepositoryError
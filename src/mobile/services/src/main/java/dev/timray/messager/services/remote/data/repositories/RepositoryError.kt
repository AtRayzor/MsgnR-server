package dev.timray.messager.services.remote.data.repositories

sealed interface RepositoryError

sealed class NetworkError : RepositoryError {
    object NoConnection : NetworkError()

    object Timeout : NetworkError()

    data class IoError(
        val message: String,
        val cause: String?,
    ) : NetworkError()

    data class HttpError(
        val code: Int,
        val message: String,
    ) : NetworkError()
}

sealed class LocalStorageError : RepositoryError {
    object NoStoragePermission : LocalStorageError()

    object NoStorageSpace : LocalStorageError()

    object NoStorage : LocalStorageError()

    object ValueNotFound : LocalStorageError()
}

data class RuntimeError(
    val message: String,
    val exception: Throwable,
) : RepositoryError

data class UnknownError(
    val message: String,
) : RepositoryError

object EmptyError : RepositoryError

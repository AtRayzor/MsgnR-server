package dev.timray.messager.data.repositories

sealed class RepositoryResponse<T, E> {
    data class Success<T, E>(val data: T) : RepositoryResponse<T, E>()
    data class Error<T,E>(val error: E) : RepositoryResponse<T, E>()
}
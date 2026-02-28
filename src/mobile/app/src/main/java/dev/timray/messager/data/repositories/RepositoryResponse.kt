package dev.timray.messager.data.repositories

sealed class RepositoryResponse<out T, out E> {
    data class Success<T, E>(val data: T) : RepositoryResponse<T, E>()
    data class Error<T,E>(val error: E) : RepositoryResponse<T, E>()
}

fun <T, U, E> RepositoryResponse.Error<T,E>.convert() : RepositoryResponse.Error<U, E> =
    RepositoryResponse.Error(error)
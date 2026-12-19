package dev.timray.messager.data.remote.repositories

import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.remote.data.repositories.RuntimeError

internal suspend fun <R> mapExceptions(block: suspend () -> RepositoryResponse<R>) =
    try {
        block()
    } catch (exc: Throwable) {
        RepositoryResponse.Error(
            RuntimeError(
                message =
                    exc.message
                        ?: "An exception of type '${exc::class.qualifiedName}' was caught. " +
                        "The exception not provide an error message.",
                exception = exc,
            ),
        )
    }

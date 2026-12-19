package dev.timray.messager.services.data.repositories

import dev.timray.messager.services.data.remote.clients.HttpResponse
import dev.timray.messager.services.data.remote.contracts.accounts.ProblemDetails
import dev.timray.messager.services.data.remote.repositories.EmptyError
import dev.timray.messager.services.data.remote.repositories.NetworkError
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import io.ktor.util.reflect.typeInfo

suspend fun <T> HttpResponse<T>.toRepositoryResponse(): RepositoryResponse<T, RepositoryError> =
    mapToRepositoryResponse { response -> response }

suspend fun <T, R> HttpResponse<T>.mapToRepositoryResponse(f: (T) -> R): RepositoryResponse<R, RepositoryError> =
    when {
        success -> {
            RepositoryResponse.Success(f(body()))
        }

        else -> {
            val message =
                typedBody<ProblemDetails>(
                    typeInfo<ProblemDetails>(),
                ).detail ?: return RepositoryResponse.Error<R, RepositoryError>(EmptyError)
            RepositoryResponse.Error<R, RepositoryError>(NetworkError.HttpError(code = status, message = message))
        }
    }

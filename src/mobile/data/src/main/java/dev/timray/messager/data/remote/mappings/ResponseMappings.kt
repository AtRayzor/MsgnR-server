package dev.timray.messager.data.remote.mappings

import dev.timray.messager.services.data.remote.clients.HttpResponse
import dev.timray.messager.services.data.remote.contracts.accounts.ProblemDetails
import dev.timray.messager.services.remote.data.repositories.EmptyError
import dev.timray.messager.services.remote.data.repositories.NetworkError
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import io.ktor.util.reflect.typeInfo

internal suspend inline fun <reified T> HttpResponse<T>.toRepositoryResponse():
    RepositoryResponse<T> =
    mapToRepositoryResponse { response -> response }

internal val noContentStatusCodes = listOf(202, 204)

internal suspend inline fun <T, reified R> HttpResponse<T>.mapToRepositoryResponse(
    f: (T) -> R,
): RepositoryResponse<R> =
    when {
        noContentStatusCodes.contains(status) -> {
            val response =
                when {
                    R::class == Unit::class -> Unit as R
                    else -> null as R
                }

            RepositoryResponse.Success(response)
        }

        status < 300 -> {
            RepositoryResponse.Success(f(body()))
        }

        else -> {
            val message =
                typedBody<ProblemDetails>(
                    typeInfo<ProblemDetails>(),
                ).getMessage() ?: return RepositoryResponse.Error(EmptyError)
            RepositoryResponse.Error(NetworkError.HttpError(code = status, message = message))
        }
    }

private fun ProblemDetails.getMessage(): String? = detail ?: title ?: resolveMessage(status)

private fun resolveMessage(statusCode: Int?) =
    when (statusCode) {
        400 -> "BadRequest"
        401 -> "Unauthorized"
        403 -> "Forbidden"
        404 -> "Not Found"
        405 -> "Method Not Allowed"
        429 -> "To Many Requests"
        500 -> "Internal Server Error"
        502 -> "Bad Gateway"
        else -> "[None]"
    }

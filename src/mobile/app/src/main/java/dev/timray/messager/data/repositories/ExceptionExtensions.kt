package dev.timray.messager.data.repositories

import com.google.gson.Gson
import dev.timray.messager.data.contracts.accounts.ProblemDetails
import okio.IOException
import retrofit2.HttpException

val unknowReadError = UnknownError(
    "The server returned a response but it could not be read."
)

fun HttpException.toRepositoryError(gson: Gson): RepositoryError {
    val response = response() ?: return unknowReadError
    val body = response.errorBody()?.string() ?: return unknowReadError
    val problemDetails = gson.fromJson(body, ProblemDetails::class.java) ?: return unknowReadError

    return NetworkError.HttpError(
        code = problemDetails.status ?: response.code(),
        message = problemDetails.detail
            ?: "The server returned a response but the error message could not be read."
    )
}

fun IOException.toRepositoryError(): RepositoryError = NetworkError.IoError(
    message = message ?: "An unknown IO error occurred",
    cause = cause?.message
)
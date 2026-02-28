package dev.timray.messager.data.services

import com.google.gson.Gson
import dev.timray.messager.data.contracts.accounts.ProblemDetails
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.data.repositories.UnknownError
import retrofit2.Response

fun <T> Response<T>.repositoryError(gson: Gson): RepositoryResponse.Error<T, RepositoryError> {
    val errorBody = errorBody()
        ?: return RepositoryResponse.Error(UnknownError("The server returned an error but it could not read."))
    val problemDetails = gson.fromJson(errorBody.string(), ProblemDetails::class.java)
        ?: return RepositoryResponse.Error(UnknownError("The server returned an error but it could not read."))
    val statusCode = problemDetails.status ?: code()
    val message = problemDetails.detail ?: "An error occurred"

    return RepositoryResponse.Error(
        NetworkError.HttpError(
            code = statusCode,
            message = message
        )
    )
}
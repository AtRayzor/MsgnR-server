package dev.timray.messager.data.repositories

import com.google.gson.Gson
import okio.IOException
import retrofit2.HttpException

abstract class DataRepository(protected val gson: Gson) {
    protected suspend fun <T> send(
        callback: suspend () -> RepositoryResponse<T, RepositoryError>,
    ): RepositoryResponse<T, RepositoryError> =
        try {
            callback()
        } catch (ioExc: IOException) {
            RepositoryResponse.Error(
                NetworkError.IoError(
                    message = ioExc.message ?: "An unknown IO error occurred",
                    cause = ioExc.cause?.message ?: ""
                )
            )
        } catch (httpExc: HttpException) {
            RepositoryResponse.Error(
                httpExc.toRepositoryError(gson)
            )
        } catch (exc: Exception) {
            RepositoryResponse.Error(UnknownError("An unknown error has occurred."))
        }
}
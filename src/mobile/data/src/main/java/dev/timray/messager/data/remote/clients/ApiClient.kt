package dev.timray.messager.services.data.remote.clients

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.head
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Base class for hand-written per-tag API clients generated from
 * `src/mobile/src/openapi/KlearFarm.Server.Api.json`.
 */
abstract class ApiClient(
    protected val baseUrl: String,
    protected val httpClient: HttpClient,
) {
    protected fun url(path: String) = baseUrl.trimEnd('/') + path

    protected suspend inline fun <reified TResponse> get(path: String): HttpResponse<TResponse> =
        HttpResponse.of(httpClient.get(url(path)))

    protected suspend inline fun <reified TResponse> post(path: String): HttpResponse<TResponse> =
        HttpResponse.of(httpClient.post(url(path)))

    protected suspend inline fun <reified TResponse> head(path: String): HttpResponse<TResponse> =
        HttpResponse.of(httpClient.head(url(path)))

    protected suspend inline fun <reified TResponse, reified TBody> post(
        path: String,
        body: TBody,
        accessToken: String? = null,
    ): HttpResponse<TResponse> =
        HttpResponse.of(
            httpClient.post(url(path)) {
                contentType(ContentType.Application.Json)
                setBody(body)

                if (accessToken != null) {
                    headers["Authorization"] = "Bearer $accessToken"
                }
            },
        )
}

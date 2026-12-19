package dev.timray.messager.services.data.remote.clients

import io.ktor.client.HttpClient

class UtilityEndpointsApi(
    baseUrl: String,
    httpClient: HttpClient,
) : ApiClient(baseUrl, httpClient) {
    suspend fun checkConnection() = get<Unit>("/connection-check")
}

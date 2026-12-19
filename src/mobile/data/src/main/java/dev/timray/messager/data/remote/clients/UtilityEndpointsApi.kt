package dev.timray.messager.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.services.data.remote.clients.ApiClient
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
internal class UtilityEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient(networkAddresses.apiUrl, httpClient) {
    suspend fun checkConnection() = get<Unit>("/connection-check")
}

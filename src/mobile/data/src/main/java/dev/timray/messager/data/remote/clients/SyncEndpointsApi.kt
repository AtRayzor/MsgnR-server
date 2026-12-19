package dev.timray.messager.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.services.data.remote.clients.ApiClient
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
class SyncEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient(networkAddresses.apiUrl, httpClient) {
    suspend fun sync(
        path: String,
        json: String,
    ) = post<Unit, String>(path = path, body = json)
}

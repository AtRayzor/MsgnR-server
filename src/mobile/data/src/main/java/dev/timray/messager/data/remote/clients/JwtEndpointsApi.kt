package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
class JwtEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient("${networkAddresses.apiUrl}/accounts/tokens", httpClient) {
    suspend fun refreshTokens(request: RefreshTokensRequest) = post<RefreshTokensResponse, RefreshTokensRequest>("/action:refresh", request)
}

package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensResponse
import io.ktor.client.HttpClient
import javax.inject.Inject

class JwtEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient(baseUrl, httpClient) {
        suspend fun refreshTokens(request: RefreshTokensRequest) =
            post<RefreshTokensResponse, RefreshTokensRequest>("/action:refresh", request)
    }

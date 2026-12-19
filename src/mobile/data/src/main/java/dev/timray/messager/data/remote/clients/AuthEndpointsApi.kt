package dev.timray.messager.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.services.data.remote.clients.ApiClient
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
class AuthEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient("${networkAddresses.apiUrl}/auth", httpClient) {
    suspend fun signIn(request: SignInRequest) =
        post<SignInResponse?, SignInRequest>("/action:signin", request)

    suspend fun register(request: RegistrationRequest) =
        post<Unit, RegistrationRequest>("/action:register", request)

    suspend fun signOut() = post<Unit>("/action:signout")
}

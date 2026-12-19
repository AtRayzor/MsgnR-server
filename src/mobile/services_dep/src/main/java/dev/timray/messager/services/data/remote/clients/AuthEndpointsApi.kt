package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInResponse
import io.ktor.client.HttpClient
import javax.inject.Inject

class AuthEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient(baseUrl, httpClient) {
        suspend fun signIn(request: SignInRequest) = post<SignInResponse, SignInRequest>("/action:signin", request)

        suspend fun register(request: RegistrationRequest) = post<Unit, RegistrationRequest>("/action:register", request)

        suspend fun signOut() = post<Unit>("/action:signout")
    }

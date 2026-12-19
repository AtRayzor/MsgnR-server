package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.accounts.AccountPreferencesQueryResponse
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandResponse
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UploadAvatarCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UserInfoQueryResponse
import io.ktor.client.HttpClient
import javax.inject.Inject

class AccountEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient("$baseUrl/accounts", httpClient) {
        suspend fun registerInstallation(request: RegisterInstallationRequest) =
            post<Unit, RegisterInstallationRequest>("/installations/action:register", request)

        suspend fun createProfile(command: CreateProfileCommand) =
            post<CreateProfileCommandResponse, CreateProfileCommand>("/profiles/data:create", command)

        suspend fun updateProfile(command: UpdateProfileCommand) = post<Unit, UpdateProfileCommand>("/profiles/data:update", command)

        suspend fun storePreferences(command: StorePreferencesCommand) =
            post<Unit, StorePreferencesCommand>("/preferences/data:store", command)

        suspend fun queryPreferences() = get<AccountPreferencesQueryResponse>("/preferences/data:query")

        suspend fun updateCredentials(command: UpdateCredentialsCommand) =
            post<Unit, UpdateCredentialsCommand>("/credentials/action:update", command)

        suspend fun uploadAvatar(command: UploadAvatarCommand) = post<Unit, UploadAvatarCommand>("/profiles/avatar/media:upload", command)

        suspend fun queryUserInfo() = get<UserInfoQueryResponse>("/info:query")
    }

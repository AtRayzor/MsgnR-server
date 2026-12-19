package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.data.remote.contracts.accounts.UpdateEmailVerificationStatusRequest
import dev.timray.messager.data.remote.contracts.accounts.UpdatedUserInfoQueryResponse
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandResponse
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UploadAvatarRequest
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
internal class AccountEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient("${networkAddresses.apiUrl}/accounts", httpClient) {
    suspend fun registerInstallation(request: RegisterInstallationRequest) =
        post<Unit, RegisterInstallationRequest>(
            "/installations/action:register",
            request,
        )

    suspend fun queryNewUserInfo() = get<NewUserInfoQueryResponse>("/new:query")

    suspend fun queryUpdatedUserInfo() = get<UpdatedUserInfoQueryResponse>("/new:query")

    suspend fun createProfile(command: CreateProfileCommand) =
        post<CreateProfileCommandResponse, CreateProfileCommand>(
            "/profiles/data:create",
            command,
        )

    suspend fun updateProfile(command: UpdateProfileCommand) = post<Unit, UpdateProfileCommand>("/profiles/data:update", command)

    suspend fun storePreferences(command: StorePreferencesCommand) =
        post<Unit, StorePreferencesCommand>(
            "/preferences/data:store",
            command,
        )

    suspend fun queryPreferences() =
        get<dev.timray.messager.services.data.remote.contracts.accounts.AccountPreferencesQueryResponse>("/preferences/data:query")

    suspend fun updateCredentials(command: UpdateCredentialsCommand) =
        post<Unit, UpdateCredentialsCommand>(
            "/credentials/action:update",
            command,
        )

    suspend fun uploadAvatar(command: UploadAvatarRequest) =
        post<Unit, UploadAvatarRequest>(
            "/profiles/avatar/media:upload",
            command,
        )

    suspend fun updateEmailVerificationStatus(
        request: UpdateEmailVerificationStatusRequest,
        accessToken: String,
    ) = post<Unit, UpdateEmailVerificationStatusRequest>("/action:verify", request, accessToken)
}

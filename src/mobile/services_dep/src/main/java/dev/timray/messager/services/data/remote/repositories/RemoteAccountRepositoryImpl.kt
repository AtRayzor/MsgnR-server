package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandResponseDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarCommandDto
import dev.timray.messager.data.remote.mappings.toCommand
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.AccountEndpointsApi
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequestParams
import dev.timray.messager.services.data.remote.repositories.RemoteAccountRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class RemoteAccountRepositoryImpl(
    private val endpointsApi: AccountEndpointsApi,
    @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
) : RemoteAccountRepository {
    override suspend fun registerInstallation(fid: String) =
        withContext(dispatcher) {
            RegisterInstallationRequest(RegisterInstallationRequestParams(fid))
                .let { request ->
                    endpointsApi.registerInstallation(request).toRepositoryResponse()
                }
        }

    override suspend fun createProfile(dto: CreateProfileCommandDto): RepositoryResponse<CreateProfileCommandResponseDto, RepositoryError> =
        withContext(dispatcher) {
            endpointsApi.createProfile(dto.toCommand()).toRepositoryResponse()
        }

    override suspend fun updateProfile(dto: UpdateProfileCommandDto) =
        withContext(dispatcher) {
            endpointsApi.updateProfile(dto.toCommand()).toRepositoryResponse()
        }

    override suspend fun storePreferences(dto: StorePreferencesCommandDto) =
        withContext(dispatcher) {
            endpointsApi.storePreferences(dto.toCommand()).toRepositoryResponse()
        }

    override suspend fun queryPreferences() =
        withContext(dispatcher) {
            endpointsApi.queryPreferences().mapToRepositoryResponse { response -> response.toDTO() }
        }

    override suspend fun updateCredentials(dto: UpdateCredentialsCommandDto) =
        withContext(dispatcher) {
            endpointsApi.updateCredentials(dto.toCommand()).toRepositoryResponse()
        }

    override suspend fun uploadAvatar(dto: UploadAvatarCommandDto) =
        withContext(dispatcher) {
            endpointsApi.uploadAvatar(dto.toCommand()).toRepositoryResponse()
        }

    override suspend fun queryUserInfo() =
        withContext(dispatcher) {
            endpointsApi.queryUserInfo().toRepositoryResponse()
        }
}

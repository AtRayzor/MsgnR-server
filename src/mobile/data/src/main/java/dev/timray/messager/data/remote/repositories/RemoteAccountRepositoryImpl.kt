package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.data.remote.contracts.accounts.UpdatedUserInfoQueryResponse
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarRequestDto
import dev.timray.messager.data.remote.mappings.mapToRepositoryResponse
import dev.timray.messager.data.remote.mappings.toCommand
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.data.remote.mappings.toRepositoryResponse
import dev.timray.messager.data.remote.mappings.toRequest
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.AccountEndpointsApi
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequestParams
import dev.timray.messager.services.remote.data.dtos.accounts.CreateProfileCommandResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateEmailVerificationStatusDto
import dev.timray.messager.services.remote.data.repositories.RemoteAccountRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(AppScope::class, binding = binding<InternalRemoteAccountRepository>())
@ContributesBinding(AppScope::class, binding = binding<RemoteAccountRepository>())
internal class RemoteAccountRepositoryImpl(
    private val endpointsApi: AccountEndpointsApi,
    @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
) : InternalRemoteAccountRepository {
    override suspend fun registerInstallation(fid: String) =
        withContext(dispatcher) {
            mapExceptions {
                RegisterInstallationRequest(RegisterInstallationRequestParams(fid))
                    .let { request ->
                        endpointsApi.registerInstallation(request).toRepositoryResponse()
                    }
            }
        }

    override suspend fun updateEmailVerificationStatus(dto: UpdateEmailVerificationStatusDto): RepositoryResponse<Unit> =
        withContext(dispatcher) {
            mapExceptions {
                dto.toRequest().let { request ->
                    endpointsApi.updateEmailVerificationStatus(request, dto.accessToken).toRepositoryResponse()
                }
            }
        }

    override suspend fun createProfile(dto: CreateProfileCommandDto): RepositoryResponse<CreateProfileCommandResponseDto> =
        withContext(dispatcher) {
            mapExceptions {
                dto.toCommand().let { command ->
                    endpointsApi.createProfile(command).mapToRepositoryResponse { response -> response.toDTO() }
                }
            }
        }

    override suspend fun updateProfile(dto: UpdateProfileCommandDto) =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.updateProfile(dto.toCommand()).toRepositoryResponse()
            }
        }

    override suspend fun storePreferences(dto: StorePreferencesCommandDto) =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.storePreferences(dto.toCommand()).toRepositoryResponse()
            }
        }

    override suspend fun queryPreferences() =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.queryPreferences().mapToRepositoryResponse { response -> response.toDTO() }
            }
        }

    override suspend fun updateCredentials(dto: UpdateCredentialsCommandDto) =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.updateCredentials(dto.toCommand()).toRepositoryResponse()
            }
        }

    override suspend fun uploadAvatar(dto: UploadAvatarRequestDto) =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.uploadAvatar(dto.toRequest()).toRepositoryResponse()
            }
        }

    override suspend fun queryNewUserInfo(): RepositoryResponse<NewUserInfoQueryResponse> =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.queryNewUserInfo().toRepositoryResponse()
            }
        }

    override suspend fun queryUpdatedUserInfo(): RepositoryResponse<UpdatedUserInfoQueryResponse> =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.queryUpdatedUserInfo().toRepositoryResponse()
            }
        }
}

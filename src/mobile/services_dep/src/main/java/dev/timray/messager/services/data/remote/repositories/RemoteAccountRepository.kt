package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.accounts.AccountPreferencesQueryResponseDto
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandResponseDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UserInfoQueryResponseDto

interface RemoteAccountRepository {
    suspend fun registerInstallation(fid: String): RepositoryResponse<Unit, RepositoryError>

    suspend fun createProfile(dto: CreateProfileCommandDto): RepositoryResponse<CreateProfileCommandResponseDto, RepositoryError>

    suspend fun updateProfile(dto: UpdateProfileCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun storePreferences(dto: StorePreferencesCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun queryPreferences(): RepositoryResponse<AccountPreferencesQueryResponseDto, RepositoryError>

    suspend fun updateCredentials(dto: UpdateCredentialsCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun uploadAvatar(dto: UploadAvatarCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun queryUserInfo(): RepositoryResponse<UserInfoQueryResponseDto, RepositoryError>
}

package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.AccountPreferencesQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.CreateProfileCommandResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateEmailVerificationStatusDto

interface RemoteAccountRepository {
    suspend fun registerInstallation(fid: String): RepositoryResponse<Unit>

    suspend fun updateEmailVerificationStatus(dto: UpdateEmailVerificationStatusDto): RepositoryResponse<Unit>

    suspend fun createProfile(dto: CreateProfileCommandDto): RepositoryResponse<CreateProfileCommandResponseDto>

    suspend fun updateProfile(dto: UpdateProfileCommandDto): RepositoryResponse<Unit>

    suspend fun storePreferences(dto: StorePreferencesCommandDto): RepositoryResponse<Unit>

    suspend fun queryPreferences(): RepositoryResponse<AccountPreferencesQueryResponseDto>

    suspend fun updateCredentials(dto: UpdateCredentialsCommandDto): RepositoryResponse<Unit>

    suspend fun uploadAvatar(dto: UploadAvatarRequestDto): RepositoryResponse<Unit>
}

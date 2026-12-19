package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto

interface RemoteAuthRepository {
    suspend fun register(dto: RegistrationRequestDto): RepositoryResponse<Unit>

    suspend fun signIn(dto: SignInRequestDto): RepositoryResponse<SignInResponseDto?>

    suspend fun signOut(): RepositoryResponse<Unit>
}

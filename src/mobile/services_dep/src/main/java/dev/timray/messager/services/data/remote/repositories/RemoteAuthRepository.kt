package dev.timray.messager.services.data.remote.repositories

import SignInResponseDto
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto

interface RemoteAuthRepository {
    suspend fun register(dto: RegistrationRequestDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun signIn(dto: SignInRequestDto): RepositoryResponse<SignInResponseDto, RepositoryError>

    suspend fun signOut(): RepositoryResponse<Unit, RepositoryError>
}

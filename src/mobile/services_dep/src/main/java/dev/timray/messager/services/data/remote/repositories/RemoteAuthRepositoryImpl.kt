package dev.timray.messager.services.data.repositories

import SignInResponseDto
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.AuthEndpointsApi
import dev.timray.messager.services.data.remote.mappings.toRequest
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface RemoteAuthRepository {
    suspend fun register(dto: RegistrationRequestDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun signIn(dto: SignInRequestDto): RepositoryResponse<SignInResponseDto, RepositoryError>

    suspend fun signOut(): RepositoryResponse<Unit, RepositoryError>
}

class RemoteAuthRepositoryImpl
    @Inject
    constructor(
        private val endpointsApi: AuthEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteAuthRepository {
        override suspend fun register(dto: RegistrationRequestDto) =
            withContext(dispatcher) {
                endpointsApi.register(dto.toRequest()).toRepositoryResponse()
            }

        override suspend fun signIn(dto: SignInRequestDto): RepositoryResponse<SignInResponseDto, RepositoryError> =
            withContext(dispatcher) {
                endpointsApi.signIn(dto.toRequest()).toRepositoryResponse()
            }

        override suspend fun signOut() =
            withContext(dispatcher) {
                endpointsApi.signOut().toRepositoryResponse()
            }
    }

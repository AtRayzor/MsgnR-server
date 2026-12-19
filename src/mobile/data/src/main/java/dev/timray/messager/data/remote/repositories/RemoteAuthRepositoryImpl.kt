package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.clients.AuthEndpointsApi
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.data.remote.mappings.mapToRepositoryResponse
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.data.remote.mappings.toRepositoryResponse
import dev.timray.messager.data.remote.mappings.toRequest
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.services.remote.data.repositories.RemoteAuthRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@ContributesBinding(AppScope::class)
class RemoteAuthRepositoryImpl
    constructor(
        private val endpointsApi: AuthEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteAuthRepository {
        override suspend fun register(dto: RegistrationRequestDto) =
            withContext(dispatcher) {
                mapExceptions {
                    endpointsApi.register(dto.toRequest()).toRepositoryResponse()
                }
            }

        override suspend fun signIn(dto: SignInRequestDto): RepositoryResponse<SignInResponseDto?> =
            withContext(dispatcher) {
                mapExceptions {
                    endpointsApi
                        .signIn(
                            dto.toRequest(),
                        ).mapToRepositoryResponse { response -> response?.toDTO() }
                }
            }

        override suspend fun signOut() =
            withContext(dispatcher) {
                mapExceptions {
                    endpointsApi.signOut().toRepositoryResponse()
                }
            }
    }

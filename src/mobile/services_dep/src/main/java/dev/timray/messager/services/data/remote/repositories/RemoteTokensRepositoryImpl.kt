package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.JwtEndpointsApi
import dev.timray.messager.services.data.remote.mappings.toRequest
import dev.timray.messager.services.data.remote.repositories.RemoteTokensRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteTokensRepositoryImpl
    @Inject
    constructor(
        private val endpointsApi: JwtEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteTokensRepository {
        override suspend fun refreshTokens(dto: RefreshTokensRequestDto): RepositoryResponse<RefreshTokensResponseDto, RepositoryError> =
            withContext(dispatcher) {
                endpointsApi.refreshTokens(dto.toRequest()).toRepositoryResponse()
            }
    }

package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.mappings.mapToRepositoryResponse
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.data.remote.mappings.toRequest
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.JwtEndpointsApi
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.services.remote.data.repositories.RemoteTokensRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@ContributesBinding(AppScope::class)
class RemoteTokenRepositoryImpl(
    @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    private val endpointsApi: JwtEndpointsApi,
) : RemoteTokensRepository {
    override suspend fun refreshTokens(dto: RefreshTokensRequestDto): RepositoryResponse<RefreshTokensResponseDto> =
        withContext(dispatcher) {
            mapExceptions {
                endpointsApi.refreshTokens(dto.toRequest()).mapToRepositoryResponse { response -> response.toDTO() }
            }
        }
}

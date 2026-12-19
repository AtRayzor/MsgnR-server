package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensResponseDto

interface RemoteTokensRepository {
    suspend fun refreshTokens(dto: RefreshTokensRequestDto): RepositoryResponse<RefreshTokensResponseDto, RepositoryError>
}

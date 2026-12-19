package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensResponseDto

interface RemoteTokensRepository {
    suspend fun refreshTokens(dto: RefreshTokensRequestDto): RepositoryResponse<RefreshTokensResponseDto>
}

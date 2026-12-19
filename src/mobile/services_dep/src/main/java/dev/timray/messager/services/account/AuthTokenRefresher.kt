package dev.timray.messager.services.account

import com.auth0.jwt.JWT
import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensResponse
import dev.timray.messager.services.data.remote.repositories.RemoteTokensRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import dev.timray.messager.services.security.AuthenticationToken
import dev.timray.messager.services.security.AuthenticationTokens
import javax.inject.Inject
import javax.inject.Singleton

sealed interface RefreshTokensResult {
    data class Success(
        val tokens: AuthenticationTokens.Both,
    ) : RefreshTokensResult

    object Failure : RefreshTokensResult
}

@Singleton
class AuthTokenRefresher
    @Inject
    constructor(
        private val tokensRepository: RemoteTokensRepository,
    ) {
        suspend fun refreshTokens(refreshToken: String) =
            when (val response = tokensRepository.refreshTokens(RefreshTokensRequestDto(refreshToken))) {
                is RepositoryResponse.Error<*, *> -> {
                    RefreshTokensResult.Failure
                }

                is RepositoryResponse.Success<RefreshTokensResponse, *> -> {
                    val refreshToken = AuthenticationToken.Valid(JWT.decode(response.data.refreshToken))
                    val accessToken = AuthenticationToken.Valid(JWT.decode(response.data.accessToken))
                    RefreshTokensResult.Success(AuthenticationTokens.Both(accessToken, refreshToken))
                }
            }
    }

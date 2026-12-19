package dev.timray.messager.services.account

import com.auth0.jwt.JWT
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.services.remote.data.repositories.RemoteTokensRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.Inject

@Inject
class AuthTokenRefresher(
    private val tokensStore: AuthenticationTokensStore,
    private val tokensRepository: RemoteTokensRepository,
) {
    suspend fun refreshTokens(): AuthenticationTokens =
        (
            tokensStore
                .authTokens
                as? AuthenticationTokens.RefreshOnly
        )?.refreshToken
            ?.token
            ?.let { refreshToken ->
                when (
                    @Suppress("UNCHECKED_CAST")
                    val response =
                        tokensRepository.refreshTokens(
                            RefreshTokensRequestDto(refreshToken),
                        )
                ) {
                    is RepositoryResponse.Error<*> -> {
                        AuthenticationTokens.None
                    }

                    is RepositoryResponse.Success<RefreshTokensResponseDto> -> {
                        val refreshToken = JWT.decode(response.data.refreshToken)
                        val accessToken = JWT.decode(response.data.accessToken)
                        AuthenticationTokens.Both(accessToken, refreshToken)
                    }
                }
            } ?: AuthenticationTokens.None
}

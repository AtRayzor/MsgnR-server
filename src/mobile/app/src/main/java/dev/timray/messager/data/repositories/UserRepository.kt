package dev.timray.messager.data.repositories

import dev.timray.messager.data.dtos.FetchUserInfoResponseDto
import dev.timray.messager.data.dtos.RefreshTokensResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus
import kotlinx.coroutines.delay

val isAuthenticated = false

class UserRepository {
    suspend fun getUserInfo(): RepositoryResponse<FetchUserInfoResponseDto, NetworkError> {
        delay(5000)

        if (!isAuthenticated) return RepositoryResponse.Error(
            NetworkError.ServerError(
                401,
                "Unauthorized"
            )
        )

        val response = FetchUserInfoResponseDto(
            accountId = "1234567890",
            displayName = "John",
            email = "john.mclean@examplepetstore.com",
            resourceId = "1234567890",
            accountStatus = AccountStatus.Active,
            emailStatus = EmailStatus.Verified
        )

        return RepositoryResponse.Success(response)
    }

    suspend fun refreshTokens(): RepositoryResponse<RefreshTokensResponseDto, NetworkError> {
        return RepositoryResponse.Success(
            RefreshTokensResponseDto(
                "newAccessToken",
                "newRefreshToken"
            )
        )
    }
}
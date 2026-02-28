package dev.timray.messager.data.repositories

import com.google.gson.Gson
import dev.timray.messager.data.contracts.accounts.RefreshTokensRequestModel
import dev.timray.messager.data.credentials.CredentialsManager
import dev.timray.messager.data.dtos.accounts.CreateProfileEndpointResponseDto
import dev.timray.messager.data.dtos.accounts.CreateProfileRequestDto
import dev.timray.messager.data.dtos.accounts.FetchUserInfoResponseDto
import dev.timray.messager.data.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.mappings.toEndpointModel
import dev.timray.messager.data.services.AuthApiService


class UserRepository(
    private val authApiService: AuthApiService,
    private val credentialsManager: CredentialsManager,
    gson: Gson
) : DataRepository(gson) {
    suspend fun getUserInfo(accessToken: String): RepositoryResponse<FetchUserInfoResponseDto, RepositoryError> =
        send {
            RepositoryResponse.Success(
                authApiService.fetchAccountInfo("Bearer $accessToken").toDTOs()
            )
        }

    suspend fun refreshTokens(): RepositoryResponse<RefreshTokensResponseDto, RepositoryError> =
        send {
            val refreshToken =
                credentialsManager.refreshToken.get() ?: return@send RepositoryResponse.Error(
                    LocalStorageError.ValueNotFound
                )
            val model = authApiService.refreshTokens(RefreshTokensRequestModel(refreshToken))

            credentialsManager.refreshToken.set(model.refreshToken)

            RepositoryResponse.Success(model)
        }


    suspend fun createProfile(
        accessToken: String,
        request: CreateProfileRequestDto
    ): RepositoryResponse<CreateProfileEndpointResponseDto, RepositoryError> =
        send {


            val response = authApiService.createProfile(
                "Bearer $accessToken",
                request.toEndpointModel()
            )

            return@send RepositoryResponse.Success(response)
        }

    suspend fun signOut(accessToken: String) =
        send {
            authApiService.requestSignOut("Bearer $accessToken")
            RepositoryResponse.Success(Unit)
        }
}
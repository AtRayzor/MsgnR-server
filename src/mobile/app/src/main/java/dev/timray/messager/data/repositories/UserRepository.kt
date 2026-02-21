package dev.timray.messager.data.repositories

import com.google.gson.Gson
import dev.timray.messager.data.contracts.RefreshTokensRequestModel
import dev.timray.messager.data.credentials.CredentialsManager
import dev.timray.messager.data.dtos.CreateProfileEndpointResponseDto
import dev.timray.messager.data.dtos.CreateProfileRequestDto
import dev.timray.messager.data.dtos.FetchUserInfoResponseDto
import dev.timray.messager.data.dtos.RefreshTokensResponseDto
import dev.timray.messager.data.mappings.toDto
import dev.timray.messager.data.mappings.toEndpointModel
import dev.timray.messager.data.services.AuthApiService
import okio.IOException
import retrofit2.HttpException


class UserRepository(
    private val authApiService: AuthApiService,
    private val credentialsManager: CredentialsManager,
    gson: Gson
) : DataRepository(gson) {
    suspend fun getUserInfo(accessToken: String): RepositoryResponse<FetchUserInfoResponseDto, RepositoryError> =
        send {
            RepositoryResponse.Success(
                authApiService.fetchAccountInfo("Bearer $accessToken").toDto()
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
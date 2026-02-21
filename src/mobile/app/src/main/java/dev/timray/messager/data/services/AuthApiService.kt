package dev.timray.messager.data.services

import dev.timray.messager.data.contracts.CreateProfileEndpointRequest
import dev.timray.messager.data.contracts.CreateProfileEndpointResponseModel
import dev.timray.messager.data.contracts.FetchUserInfoResponseModel
import dev.timray.messager.data.contracts.RefreshTokensRequestModel
import dev.timray.messager.data.contracts.RefreshTokensResponseModel
import dev.timray.messager.data.contracts.RegisterEndpointRequest
import dev.timray.messager.data.contracts.SignInEndpointRequest
import dev.timray.messager.data.contracts.SignInEndpointResponseModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {
    @POST("signin")
    suspend fun requestSignIn(@Body body: SignInEndpointRequest): SignInEndpointResponseModel

    @POST("registration")
    suspend fun requestRegistration(@Body body: RegisterEndpointRequest)

    @POST("signout")
    suspend fun requestSignOut(@Header("Authorization") authorizationHeader: String)

    @POST("accounts/profiles")
    suspend fun createProfile(
        @Header("Authorization") authorizationHeader: String,
        @Body body: CreateProfileEndpointRequest
    ): CreateProfileEndpointResponseModel

    @POST("accounts/tokens")
    suspend fun refreshTokens(@Body body: RefreshTokensRequestModel): RefreshTokensResponseModel

    @GET("accounts/info")
    suspend fun fetchAccountInfo(@Header("Authorization") authorizationHeader: String): FetchUserInfoResponseModel
}
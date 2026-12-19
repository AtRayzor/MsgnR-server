package dev.timray.messager.services.account

import SignInResponseDto
import dev.timray.messager.services.SignInResponse
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequestPayload
import dev.timray.messager.services.data.remote.repositories.RemoteAuthRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
interface SignInManager {
    suspend fun checkIdentity(email: String): Boolean

    suspend fun signIn(
        email: String,
        password: String,
    ): SignInResponse
}

@Singleton
internal class SignInManagerImpl
    @Inject
    constructor(
        private val authApiService: RemoteAuthRepository,
        private val authorizationHandler: AuthorizationHandler,
    ) : SignInManager {
        override suspend fun checkIdentity(email: String): Boolean =
            authApiService.signIn(SignInRequestPayload.IdentityStage(email)) is RepositoryResponse.Success<*, *>

        override suspend fun signIn(
            email: String,
            password: String,
        ) = when (
            val response =
                authApiService.signIn(
                    SignInRequestPayload.CredentialsStage(email = email, password = password),
                )
        ) {
            is RepositoryResponse.Error<*, RepositoryError> -> {
                SignInResponse.Error(response.error)
            }

            is RepositoryResponse.Success<SignInResponseDto, *> -> {
                // TODO: Fix input error
                // authorizationHandler.authorize(response.data)
                SignInResponse.Success(response.data)
            }
        }
    }

package dev.timray.messager.services.account

import dev.timray.messager.core.accounts.AuthStage
import dev.timray.messager.services.RegistrationResponse
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequestPayload
import dev.timray.messager.services.data.remote.repositories.RemoteAuthRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import javax.inject.Inject
import javax.inject.Singleton

interface RegistrationService {
    suspend fun checkRegistrationIdentity(email: String): RegistrationResponse

    suspend fun register(
        stage: AuthStage,
        email: String,
        password: String,
        repeatedPassword: String,
        sessionId: String,
    ): RegistrationResponse
}

@Singleton
internal class RegistrationServiceImpl
    @Inject
    constructor(
        val authRepository: RemoteAuthRepository,
    ) : RegistrationService {
        override suspend fun checkRegistrationIdentity(email: String): RegistrationResponse =
            when (
                val response =
                    authRepository.register(
                        RegistrationRequestPayload.IdentityStage(
                            email,
                        ),
                    )
            ) {
                is RepositoryResponse.Error<*, RepositoryError> -> RegistrationResponse.Error(response.error)
                is RepositoryResponse.Success<*, *> -> RegistrationResponse.Success
            }

        override suspend fun register(
            stage: AuthStage,
            email: String,
            password: String,
            repeatedPassword: String,
            sessionId: String,
        ): RegistrationResponse {
            authRepository.register(
                RegistrationRequestPayload.CredentialsStage(
                    email = email,
                    password = password,
                    repeatedPassword = repeatedPassword,
                ),
            )
            return RegistrationResponse.Success
        }
    }

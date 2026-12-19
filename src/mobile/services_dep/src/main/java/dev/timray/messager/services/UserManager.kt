package dev.timray.messager.services

import android.util.Log
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.services.account.AccessTokenProvider
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.account.CoreAccessTokenProvider
import dev.timray.messager.services.account.RegistrationService
import dev.timray.messager.services.account.RegistrationServiceImpl
import dev.timray.messager.services.account.SignInManager
import dev.timray.messager.services.account.SignInManagerImpl
import dev.timray.messager.services.account.SignOutService
import dev.timray.messager.services.account.SignOutServiceImpl
import dev.timray.messager.services.data.remote.repositories.NetworkError
import dev.timray.messager.services.data.remote.repositories.RemoteAccountRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import dev.timray.messager.services.state.AccountState
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class UserManager
    @Inject
    internal constructor(
        signInManager: SignInManagerImpl,
        outServiceImpl: SignOutServiceImpl,
        registrationService: RegistrationServiceImpl,
        private val accessTokenProvider: CoreAccessTokenProvider,
        private val accountStateProvider: AccountStateProvider,
        private val accountRepository: RemoteAccountRepository,
    ) : AccessTokenProvider by accessTokenProvider,
        AccountStateProvider by accountStateProvider,
        RegistrationService by registrationService,
        SignInManager by signInManager,
        SignOutService by outServiceImpl {
        suspend fun waitForOnboardedUserInfo(): UserInfo.Onboarded {
            var state = accountState
            while (state !is AccountState.ConnectedAuthorized.Onboarded) {
                delay(50.milliseconds)
                state = accountState
            }

            return state.userInfo
        }

        suspend fun createProfile(
            givenName: String,
            familyName: String,
            displayName: String,
            phoneNumber: String,
            birthdate: LocalDate,
        ) {
            val currentState = accountStateFlow

            if (currentState !is AccountState.ConnectedAuthorized) error("Only authenticated users may be onboarded.")

            val request =
                CreateProfileCommandDto(
                    givenName,
                    familyName,
                    displayName,
                    birthdate,
                    phoneNumber,
                )
            accountRepository.createProfile(request)
        }

        suspend fun updateCredentials(dto: UpdateCredentialsCommandDto) {
            val currentState = accountStateFlow

            if (currentState !is AccountState.ConnectedAuthorized) error("Only authenticated users may be onboarded.")

            accountRepository.updateCredentials(dto)
        }

        suspend fun updateProfile(
            email: String? = null,
            givenName: String? = null,
            familyName: String? = null,
            displayName: String? = null,
            phoneNumber: String? = null,
            birthdate: LocalDate? = null,
        ) {
            val currentState = accountStateFlow

            if (currentState !is AccountState.ConnectedAuthorized) error("Only authenticated users may be onboarded.")

            val request =
                UpdateProfileCommandDto(
                    email = email,
                    givenName = givenName,
                    familyName = familyName,
                    displayName = displayName,
                    birthdate = birthdate,
                    phoneNumber = phoneNumber,
                )

            when (
                val response =
                    accountRepository.updateProfile(
                        request,
                    )
            ) {
                is RepositoryResponse.Error<*, RepositoryError> if response.error is NetworkError.HttpError -> {
                    Log.e("UserManager", response.error.message)
                }

                is RepositoryResponse.Error<*, RepositoryError> -> {
                    Log.e("UserManager", "Unknown error.")
                }

                is RepositoryResponse.Success<*, *> -> {
                }
            }
        }

        suspend fun withAuthorizedAccount(callback: suspend AccountState.ConnectedAuthorized.() -> Unit) {
            accountStateFlow.let {
                if (it !is AccountState.ConnectedAuthorized || it.userInfo !is UserInfo.Onboarded) {
                    error("The user is not fully authorized.")
                }

                with(it) { callback() }
            }
        }
    }

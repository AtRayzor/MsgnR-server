package dev.timray.messager.services

import com.google.gson.Gson
import dev.timray.messager.app.AccountState
import dev.timray.messager.data.contracts.accounts.RegisterEndpointRequest
import dev.timray.messager.data.contracts.accounts.SignInEndpointRequest
import dev.timray.messager.data.credentials.CredentialsManager
import dev.timray.messager.data.dtos.accounts.CreateProfileRequestDto
import dev.timray.messager.data.dtos.accounts.FetchUserInfoResponseDto
import dev.timray.messager.data.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.repositories.LocalStorageError
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.data.repositories.UnknownError
import dev.timray.messager.data.repositories.UserRepository
import dev.timray.messager.data.repositories.toRepositoryError
import dev.timray.messager.data.services.AuthApiService
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.AuthStage
import dev.timray.messager.domains.accounts.EmailStatus
import dev.timray.messager.domains.accounts.UserInfo
import okio.IOException
import retrofit2.HttpException
import kotlinx.datetime.LocalDate


class UserManager(
    private val authApiService: AuthApiService,
    private val userRepository: UserRepository,
    private val credentialsManager: CredentialsManager,
    private val gson: Gson
) {
    var userAccountState: AccountState = AccountState.SignedOut
        private set

    private val _listeners: MutableSet<(AccountState) -> Unit> = mutableSetOf()
    private var _signInResponseDto: SignInResponseDto? = null


    val accessToken: String?
        get() {
            val currentAccountState = userAccountState

            return if (currentAccountState is AccountState.SignedIn) currentAccountState.accessToken else null
        }


    fun getAuthenticatedAccountState() =
        userAccountState.let {
            it as? AccountState.SignedIn
                ?: error("An unauthorized user tried to access a restricted route.")
        }

    fun getOnboardedUserInfo() =
        getAuthenticatedAccountState().userInfo as? UserInfo.Onboarded
            ?: error(
                "A user tried to access a restricted route having completed the onboarding process"
            )

    fun getBearerHeaderValue() = "Bearer ${getAuthenticatedAccountState().accessToken}"

    suspend fun singIn(stage: AuthStage, email: String, password: String?): SignInResponse =
        try {
            val response = authApiService.requestSignIn(
                SignInEndpointRequest(
                    stage = stage.name,
                    email = email,
                    password = password
                )
            )
            val signInResponse = SignInResponse.Success(response.toDTOs())
            _signInResponseDto = signInResponse.dto

            signInResponse
        } catch (oiExc: IOException) {
            SignInResponse.Error(
                oiExc.toRepositoryError()
            )
        } catch (httpExc: HttpException) {
            SignInResponse.Error(httpExc.toRepositoryError(gson))
        } catch (exc: Exception) {
            SignInResponse.Error(
                UnknownError(
                    exc.message ?: ""
                )
            )
        }

    suspend fun signOut() {
        userAccountState.also {
            if (it !is AccountState.SignedIn) return
            val response = userRepository.signOut(it.accessToken)
            if (response !is RepositoryResponse.Success<*, *>) return
            credentialsManager.refreshToken.remove()
            loadUserState()
        }
    }

    suspend fun initiatePostSignInEvents() {
        val responseDto = _signInResponseDto ?: return

        credentialsManager.refreshToken.set(responseDto.refreshToken)
        loadUserState()
    }

    suspend fun createProfile(
        givenName: String,
        familyName: String,
        displayName: String,
        phoneNumber: String,
        birthdate: LocalDate
    ) {
        val currentState = userAccountState

        if (currentState !is AccountState.SignedIn) error("Only authenticated users may be onboarded.")

        val request = CreateProfileRequestDto(
            givenName,
            familyName,
            displayName,
            phoneNumber,
            birthdate
        )
        userRepository.createProfile(currentState.accessToken, request)
        loadUserState()
    }

    suspend fun loadUserState() {
        loadUserStateCore()
        _listeners.forEach { it(userAccountState) }
    }

    suspend fun refreshTokens() {
        if (userAccountState is AccountState.SignedOut) {
            return
        }

        val authenticatedUserState = userAccountState as AccountState.SignedIn;

        val refreshToken = credentialsManager.refreshToken.get()
        if (refreshToken == null) {
            userAccountState = AccountState.SignedOut
            _listeners.forEach { it(userAccountState) }

            return
        }

        when (val response = userRepository.refreshTokens()) {
            is RepositoryResponse.Error<*, RepositoryError> -> {
                userAccountState = AccountState.SignedOut
            }

            is RepositoryResponse.Success<RefreshTokensResponseDto, *> -> {
                userAccountState =
                    authenticatedUserState.copy(accessToken = response.data.accessToken)
                credentialsManager.refreshToken.set(response.data.refreshToken)
            }
        }

        _listeners.forEach { it(userAccountState) }
    }

    suspend fun initializeUserState(): AccountState {
        loadUserStateCore()

        return userAccountState
    }

    fun whenAuthenticated(callback: (AccountState.SignedIn) -> Unit) {
        userAccountState.also {
            if (it !is AccountState.SignedIn) return@also
            callback(it)
        }
    }


    fun whenNotAuthenticated(callback: () -> Unit) {
        userAccountState.also {
            if (it !is AccountState.SignedOut) return@also
            callback()
        }
    }


    fun subscribe(listener: (AccountState) -> Unit) = _listeners.add(listener)

    fun unsubscribe(listener: (AccountState) -> Unit) = _listeners.remove(listener)

    private suspend fun loadUserStateCore() {
        when (val tokensResponse = userRepository.refreshTokens()) {
            is RepositoryResponse.Error<*, RepositoryError> -> {
                userAccountState = when (tokensResponse.error) {

                    is NetworkError.HttpError if tokensResponse.error.code == 401 ->
                        AccountState.SignedOut

                    LocalStorageError.ValueNotFound -> AccountState.SignedOut
                    else -> {
                        AccountState.SignedOut
                    }
                }
            }

            is RepositoryResponse.Success<RefreshTokensResponseDto, *> -> {
                when (val userInfoResponse =
                    userRepository.getUserInfo(tokensResponse.data.accessToken)) {
                    is RepositoryResponse.Error<*, *> -> {
                        when (val error = userInfoResponse.error) {
                            is NetworkError.HttpError if error.code == 401 -> error(userInfoResponse.error.message)

                            else -> {}
                        }
                    }

                    is RepositoryResponse.Success<FetchUserInfoResponseDto, *> -> {
                        val info = userInfoResponse.data

                        val userInfo =
                            if (info.emailStatus == EmailStatus.Verified && info.accountStatus == AccountStatus.Active
                                && info.profileId != null && info.displayName != null
                            ) UserInfo.Onboarded(
                                resourceId = info.resourceId,
                                profileId = info.profileId,
                                email = info.email,
                                displayName = info.displayName,
                                accountStatus = info.accountStatus,
                                emailStatus = info.emailStatus
                            ) else UserInfo.NotOnboarded(
                                resourceId = info.resourceId,
                                email = info.email,
                                accountStatus = info.accountStatus,
                                emailStatus = info.emailStatus
                            )

                        userAccountState = AccountState.SignedIn(
                            accessToken = tokensResponse.data.accessToken,
                            userInfo = userInfo
                        )

                        credentialsManager.refreshToken.set(tokensResponse.data.refreshToken)

                    }
                }
            }
        }
    }
}

class RegistrationService(val authApiService: AuthApiService, val gson: Gson) {
    suspend fun submit(
        stage: AuthStage,
        email: String,
        password: String,
        repeatedPassword: String
    ): RegistrationResponse =
        try {
            authApiService.requestRegistration(
                RegisterEndpointRequest(
                    stage = stage.name,
                    email = email,
                    password = password,
                    repeatedPassword = repeatedPassword
                )
            )
            return RegistrationResponse.Success
        } catch (oiExc: IOException) {
            RegistrationResponse.Error(
                oiExc.toRepositoryError()
            )
        } catch (httpExc: HttpException) {
            RegistrationResponse.Error(httpExc.toRepositoryError(gson))
        }

}

package dev.timray.messager.screens.auth.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.data.contracts.SignInEndpointRequest
import dev.timray.messager.data.dtos.SignInResponseDto
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.domains.accounts.AuthStage
import dev.timray.messager.domains.accounts.SignInStage
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.MainNavigator
import dev.timray.messager.navigation.Screen
import dev.timray.messager.screens.accounts.AccountScreen
import dev.timray.messager.screens.auth.AuthScreen
import dev.timray.messager.services.SignInResponse
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

internal data class SignInState(
    val stage: SignInStage = SignInStage.Identity,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
internal class SignInScreenViewModel @Inject constructor(
    private val userManager: UserManager,
    public val navigator: MainNavigator
) : ViewModel() {
    private val _state: MutableStateFlow<SignInState> = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    fun updateEmail(input: String) {
        val errorMessage = if (input.isEmpty()) "Email is required." else null

        updateState {
            it.copy(email = input, emailError = errorMessage)
        }
    }

    fun updatePassword(input: String) {
        val errorMessage = if (input.isEmpty()) "Email is required." else null
        updateState {
            it.copy(password = input, passwordError = errorMessage)
        }
    }

    fun navigateLocal(stage: SignInStage) {
        navigator.navigate(
            BackstackAction.Push(
                Screen.Auth(AuthScreen.SignIn(stage))
            )
        )

        updateState { it.copy(stage = stage) }
    }

    fun submit() {
        val currentState = getCurrentState()

        if (currentState.stage == SignInStage.Identity) {
            navigateLocal(SignInStage.Password)
        }

        if (currentState.email.isEmpty() || currentState.password.isEmpty()) {
            updateState {
                it.copy(errorMessage = "Both the username and password fields are required.")
            }
            return
        }

        SignInEndpointRequest(
            AuthStage.Password.name,
            email = currentState.email,
            password = currentState.password
        )

        viewModelScope.launch {
            val response = userManager.singIn(
                AuthStage.Password,
                email = currentState.email,
                password = currentState.password
            )

            when (response) {
                is SignInResponse.Error -> handleSignInError(response.error)
                is SignInResponse.Success -> handleSignInSuccess(response.dto)
            }
        }
    }

    private fun setErrorMessage(message: String) = getCurrentState().copy(errorMessage = message)

    fun handleSignInError(error: RepositoryError) {
        when (error) {
            is NetworkError.HttpError if error.code == 400 -> setErrorMessage("Invalid email or password.")
            is NetworkError.HttpError if error.code == 429 -> setErrorMessage("Too many sign in attempts. Please try again later.")
            else -> setErrorMessage("Sign in failed do to an unknown reason.")
        }
    }

    fun handleSignInSuccess(dto: SignInResponseDto) {
        viewModelScope.launch {
            userManager.initiatePostSignInEvents()
        }
    }

    private fun getCurrentState() = _state.value
    private fun updateState(callback: (SignInState) -> SignInState) {
        val currentState = _state.value
        _state.value = callback(currentState)
    }
}
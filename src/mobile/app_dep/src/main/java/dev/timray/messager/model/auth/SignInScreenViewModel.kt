package dev.timray.messager.model.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.core.accounts.AuthStage
import dev.timray.messager.core.accounts.SignInStage
import dev.timray.messager.data.contracts.accounts.SignInEndpointRequest
import dev.timray.messager.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.model.ErrorMessage
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AuthNavDestinationKey
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class SignInState(
    val stage: SignInStage = SignInStage.Identity,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val errorMessage: String? = null,
)

internal data class SignInErrorState(
    val hasEmailFieldError: Boolean = false,
    val hasPasswordFieldError: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel(assistedFactory = SignInScreenViewModel.Factory::class)
internal class SignInScreenViewModel @AssistedInject constructor(
    @Assisted("key") key: AuthNavEntryGroup.SignInNavEntryGroup,
    private val userManager: UserManager,
    val navigator: Navigator
) : ViewModel() {
    private var _errorFlow =
        MutableSharedFlow<ErrorMessage<AuthNavDestinationKey<AuthNavEntryGroup>>>()
    private val _state: MutableStateFlow<SignInState> =
        MutableStateFlow(initializeSignInState(SignInState()))
    val state: StateFlow<SignInState> = _state.asStateFlow()
    val errorFlow: SharedFlow<ErrorMessage<AuthNavDestinationKey<AuthNavEntryGroup>>> get() = _errorFlow


    init {
        _state.update { it.copy(stage = SignInStage.Identity) }

        viewModelScope.launch {
            navigator.navStateFlow.collect { navigationState ->
                val destination = navigationState.activeKey
                val stage = (navigationState.activeKey as? SignInNavDestinationKey)?.stage
                    ?: SignInStage.Identity
                _state.update { it.copy(stage = stage) }
            }
        }

    }

    @Composable
    fun rememberErrorState(): SignInErrorState {
        val state by state.collectAsStateWithLifecycle()
        val derivedState by remember(state.passwordError, state.emailError, state.errorMessage) {
            derivedStateOf {
                SignInErrorState(
                    hasEmailFieldError = state.emailError != null,
                    hasPasswordFieldError = state.passwordError != null,
                    errorMessage = state.errorMessage
                )
            }
        }

        return derivedState
    }

    @Composable
    fun rememberSignInIdentityState(): SignInIdentityState {
        val currentState by state.collectAsState()

        val derivedState by remember(
            currentState.email,
            currentState.emailError,
            currentState.errorMessage
        ) {
            derivedStateOf {
                val emailError =
                    if (currentState.emailError != null || !currentState.email.isEmpty())
                        currentState.emailError
                    else "Email is required."

                SignInIdentityState(
                    email = currentState.email,
                    emailError = emailError,
                    errorMessage = currentState.errorMessage,
                )
            }
        }

        return derivedState
    }

    @Composable
    fun rememberSignInPasswordState(): SignInPasswordState {
        val currentState by state.collectAsState()

        val derivedState by remember(
            currentState.password,
            currentState.passwordError,
            currentState.errorMessage,
        ) {
            derivedStateOf {
                val passwordError =
                    if (currentState.passwordError != null || !currentState.password.isEmpty())
                        currentState.passwordError
                    else
                        "Password is required."

                SignInPasswordState(
                    password = currentState.password,
                    passwordError = passwordError,
                    errorMessage = currentState.errorMessage
                )
            }
        }

        return derivedState
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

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
        navigator.navigate {
            updateStack {
                when (stage) {
                    SignInStage.Identity -> it.push(SignInNavDestinationKey.Identity)
                    SignInStage.Password -> it.push(SignInNavDestinationKey.Password)
                }
            }
        }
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
             userManager.signIn(
                AuthStage.Password,
                email = currentState.email,
                password = currentState.password
            )

        }
    }

    private fun setErrorMessage(message: String) = getCurrentState().copy(errorMessage = message)

    fun handleSignInError(error: RepositoryError) {
        when (error) {
            is NetworkError.HttpError if error.code == 400 -> setErrorMessage("Invalid email or password.")
            is NetworkError.HttpError if error.code == 429 -> setErrorMessage("Too many sign in attempts. Please try again later.")
            else -> setErrorMessage("Sign in failed do to an unknown reason.")
        }

        viewModelScope.launch {
            val message = _state.value.errorMessage ?: return@launch
            _errorFlow.emit(
                ErrorMessage(
                    sourceKey = SignInNavDestinationKey.factory(_state.value.stage),
                    message = message
                )
            )
        }
    }

   private suspend fun handleSignInSuccess(dto: SignInResponseDto) {
    }

    private fun getCurrentState() = _state.value
    private fun updateState(callback: (SignInState) -> SignInState) {
        val currentState = _state.value
        _state.value = callback(currentState)
    }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("key") key: AuthNavEntryGroup.SignInNavEntryGroup = AuthNavEntryGroup.SignInNavEntryGroup):
                SignInScreenViewModel
    }
}


data class SignInPasswordState(
    val password: String,
    val passwordError: String?,
    val errorMessage: String?
) {
    val isError get() = passwordError != null
}

private fun initializeSignInState(state: SignInState) =
    state.copy(
        emailError = if (state.email.isEmpty()) "Email is required." else null,
        passwordError = if (state.password.isEmpty()) "Password is required." else null,
    )
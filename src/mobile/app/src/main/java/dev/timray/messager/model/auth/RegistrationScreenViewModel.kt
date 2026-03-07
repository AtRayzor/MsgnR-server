package dev.timray.messager.model.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.connections.ServerSentEventClient
import dev.timray.messager.data.contracts.accounts.MessageEvent
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.domains.accounts.AuthStage
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.model.auth.PasswordValidationState
import dev.timray.messager.model.auth.RegistrationPostSuccessNavOptions
import dev.timray.messager.model.auth.RegistrationScreenState
import dev.timray.messager.services.RegistrationResponse
import dev.timray.messager.services.RegistrationService
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.text.iterator

data class RegistrationFieldData(
    val email: String? = null,
    val password: String? = null,
    val repeatedPassword: String? = null

)

const val emailRequiredErrorMessage: String = "Email is required."
const val invalidEmailErrorMessage: String = "Invalid email address."
const val passwordRequiredErrorMessage: String = "Password is required."
const val passwordsDoNotMatchErrorMessage: String = "Passwords do not match."

@HiltViewModel
class RegistrationScreenViewModel @Inject constructor(
    public val navigator: Navigator,
    private val registrationService: RegistrationService,
    private val sseClient: ServerSentEventClient
) :
    ViewModel() {
    private val _state: MutableStateFlow<RegistrationScreenState>
    val state: StateFlow<RegistrationScreenState>

    init {
        _state = MutableStateFlow(RegistrationScreenState(getStage()))
        state = _state.asStateFlow()


        viewModelScope.launch(Dispatchers.IO) {
            try {
                sseClient.start()
            } catch (_: Exception) {
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                sseClient.readAsFlow().collect { event ->
                    if (!event.successful) {
                        return@collect
                    }

                    navigateLocal(RegistrationStage.Notification)
                    sseClient.close()
                }
            } catch (_: Exception) {
            }
        }
    }

    fun updateEmailField(value: String?) {
        fun generateEmailError(): String? {
            if (value.isNullOrEmpty()) {
                return emailRequiredErrorMessage
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
                return invalidEmailErrorMessage
            }

            return null
        }

        val currentState = _state.value
        _state.value = currentState.copy(email = value, emailError = generateEmailError())
    }

    fun updatePassword(input: String?) {
        fun generatePasswordError(): String? {
            if (input.isNullOrEmpty()) {
                return passwordRequiredErrorMessage
            }

            return null
        }

        val currentState = _state.value
        _state.value = currentState.copy(password = input, passwordError = generatePasswordError())
        updateValidationState()
    }

    fun updateRepeatedPassword(input: String?) {
        val currentState = _state.value
        val passwordsMatch =
            currentState.password != null && currentState.password == input
        _state.value = currentState.copy(
            repeatedPassword = input,
            validationState = currentState.validationState.copy(passwordsMatch = passwordsMatch)
        )
    }

    fun submit() {
        when (getStage()) {
            RegistrationStage.Identity -> {
                navigateLocal(RegistrationStage.Password)
            }

            RegistrationStage.Password -> requestRegistration()

            else -> {}
        }
    }

    private fun requestRegistration() {
        val currentState = _state.value

        if (!currentState.validationState.isValid || currentState.hasEmailError || currentState.hasPasswordError
            || currentState.email.isNullOrEmpty()
            || currentState.password.isNullOrEmpty()
            || currentState.repeatedPassword.isNullOrEmpty()
        ) {
            _state.value = currentState.copy(errorMessage = "The provided password is invalid.")
            return
        }

        viewModelScope.launch {
            val response = registrationService.submit(
                stage = AuthStage.Password,
                email = currentState.email,
                password = currentState.password,
                repeatedPassword = currentState.repeatedPassword
            )

            when (response) {
                is RegistrationResponse.Error -> handleRegistrationErrors(response.error)

                RegistrationResponse.Success -> navigateLocal(RegistrationStage.Verification)
            }
        }
    }

    fun handleRegistrationSuccess(navOption: RegistrationPostSuccessNavOptions) {
        navigator.navigate { listOf(PublicNavDestination.Welcome) }
    }

    override fun onCleared() {
        super.onCleared()

        viewModelScope.launch(Dispatchers.IO) {
            sseClient.close()
        }
    }

    private fun handleRegistrationErrors(error: RepositoryError) {
        val currentState = _state.value

        when (error) {
            is NetworkError.HttpError if error.code == 400 -> {
                _state.value = currentState.copy(errorMessage = "Invalid email or password.")
            }

            else -> _state.value =
                currentState.copy(errorMessage = "Registration failed because of a mistake on our part.")
        }
    }

    private fun getStage(): RegistrationStage {
        val currentKey = navigator.currentLocation.destination

        if (currentKey !is RegistrationNavDestination) {
            throw Exception("Invalid navigation key.")
        }

        return currentKey.stage
    }

    fun navigateLocal(stage: RegistrationStage) {
        navigator.navigate {
            updateStack(RegistrationBackStackKey) {
                when (stage) {
                    RegistrationStage.Identity -> push(RegistrationNavDestination.Identity)
                    RegistrationStage.Password -> push(RegistrationNavDestination.Password)
                    RegistrationStage.Verification -> push(RegistrationNavDestination.Verification)
                    RegistrationStage.Notification -> push(RegistrationNavDestination.Notification)
                }
            }
        }
    }

    private fun handleSSE(event: MessageEvent) {
        if (!event.successful) {
            return
        }

        navigateLocal(RegistrationStage.Notification)
    }

    private fun updateValidationState() {
        val currentState = _state.value
        val password = currentState.password
        val repeatedPassword = currentState.repeatedPassword

        if (password == null) {
            _state.value = currentState.copy(validationState = PasswordValidationState())
            return
        }

        var passwordMatches: Boolean = password == repeatedPassword
        var hasValidLength: Boolean = password.length in 8..25
        var hasUppercase: Boolean = false
        var hasLowerCase: Boolean = false
        var hasDigit: Boolean = false
        var hasSpecialChar: Boolean = false
        var hasNoInvalidChars: Boolean = true

        for (char in password) {
            if (hasUppercase && hasLowerCase && hasDigit && hasSpecialChar && hasNoInvalidChars) {
                break
            }

            if (char.isUpperCase()) {
                hasUppercase = true
                continue
            }

            if (char.isLowerCase()) {
                hasLowerCase = true
                continue
            }

            if (char.isDigit()) {
                hasDigit = true
                continue
            }

            val code = char.code

            if (code in 33..47 || code in 58..64 || code in 91..96 || code in 123..126) {
                hasSpecialChar = true
                continue
            }

            hasNoInvalidChars = false
        }

        val validationState = PasswordValidationState(
            hasUppercase = hasUppercase,
            hasLowerCase = hasLowerCase,
            hasSpecialChar = hasSpecialChar,
            hasDigit = hasDigit,
            hasValidLength = hasValidLength,
            hasNoInvalidChars = hasNoInvalidChars,
            passwordsMatch = passwordMatches
        )
        _state.value = currentState.copy(validationState = validationState)
    }

}

data class SignInIdentityState(
    val email: String,
    val emailError: String?,
    val errorMessage: String?
) {
    val isError get() = emailError != null
}
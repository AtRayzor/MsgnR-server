package dev.timray.messager.model.auth

import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.app.InjectableDispatchers
import dev.timray.messager.connections.EventSourceFactory
import dev.timray.messager.connections.readAsFlow
import dev.timray.messager.core.accounts.AuthStage
import dev.timray.messager.core.accounts.RegistrationStage
import dev.timray.messager.data.contracts.accounts.MessageEvent
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.model.ErrorMessage
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AuthNavDestinationKey
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.services.RegistrationResponse
import dev.timray.messager.services.UserManager
import dev.timray.messager.utils.generateClientId
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RegistrationFieldData(
    val email: String? = null,
    val password: String? = null,
    val repeatedPassword: String? = null,
)

data class RegistrationErrorState(
    val hasEmailFieldError: Boolean,
    val hasPasswordError: Boolean,
    val errorMessage: String? = null,
)

const val emailRequiredErrorMessage: String = "Email is required."
const val invalidEmailErrorMessage: String = "Invalid email address."
const val passwordRequiredErrorMessage: String = "Password is required."
const val passwordsDoNotMatchErrorMessage: String = "Passwords do not match."

@HiltViewModel(assistedFactory = RegistrationScreenViewModel.Factory::class)
class RegistrationScreenViewModel
    @AssistedInject
    constructor(
        @Assisted("key") private val key: AuthNavEntryGroup.RegistrationNavEntryGroup,
        public val navigator: Navigator,
        private val userManager: UserManager,
        private val gson: Gson,
        eventSourceFactory: EventSourceFactory,
        dispatchers: InjectableDispatchers,
    ) : ViewModel() {
        private val exceptionHandler =
            CoroutineExceptionHandler(handler = { ctx, throwable ->
                Log.e("RegistrationScreenViewModel", "An runtime error has occurred.")
                val throwableType = throwable::class.qualifiedName

                when (throwable) {
                    is Exception -> {
                        Log.e(
                            "RegistrationScreenViewModel",
                            "An exception of type \"$throwableType\" was thrown.",
                        )
                    }

                    else -> {
                        Log.e(
                            "RegistrationScreenViewModel",
                            "An object of an unknown throwable type, \"$throwableType\",  was thrown.",
                        )
                    }
                }
            })
        private val job = Job()
        private val mainContext = dispatchers.default + job + exceptionHandler
        private val defaultContext = dispatchers.default + job + exceptionHandler
        private val ioContext = dispatchers.io + job + exceptionHandler
        private val _errorNotificationFlow =
            MutableSharedFlow<ErrorMessage<AuthNavDestinationKey<AuthNavEntryGroup>>>()
        private val _state =
            MutableStateFlow(RegistrationScreenState())
        val state: StateFlow<RegistrationScreenState> get() = _state.asStateFlow()
        val errorNotificationFlow: SharedFlow<ErrorMessage<AuthNavDestinationKey<AuthNavEntryGroup>>> get() = _errorNotificationFlow
        private val registrationSessionKey = generateClientId()
        private val eventSource = eventSourceFactory.create(registrationSessionKey)

        init {
            job.start()

            viewModelScope.launch(defaultContext) {
                navigator.navStateFlow.collect { navState ->
                    val key =
                        navState.activeKey as? RegistrationNavDestinationKey
                            ?: RegistrationNavDestinationKey.Identity
                    _state.update { it.copy(activeStage = key.stage) }
                }
            }

            viewModelScope.launch(ioContext) {
                eventSource
                    .readAsFlow(gson)
                    .collect {
                        withContext(mainContext) {
                            navigateLocal(RegistrationStage.Notification)
                        }
                    }
            }
        }

        @Composable
        fun rememberIdentityState(): RegistrationIdentityState {
            val viewModel = hiltViewModel<RegistrationScreenViewModel>()
            val state by viewModel.state.collectAsState()

            val identityState by remember(state.email, state.emailError, state.hasEmailError) {
                derivedStateOf {
                    RegistrationIdentityState(
                        email = state.email,
                        emailError = state.emailError,
                        hasEmailError = state.hasEmailError,
                    )
                }
            }

            return identityState
        }

        @Composable
        fun rememberPasswordState(): RegistrationPasswordState {
            val state by state.collectAsState()

            val passwordState by remember(
                state.password,
                state.passwordError,
                state.repeatedPassword,
                state.validationState,
                state.repeatedPasswordError,
            ) {
                derivedStateOf {
                    RegistrationPasswordState(
                        password = state.password,
                        passwordError = state.passwordError,
                        repeatedPassword = state.repeatedPassword,
                        repeatedPasswordError = state.repeatedPasswordError,
                        isValid = state.validationState.isValid,
                        validationState = state.validationState,
                    )
                }
            }

            return passwordState
        }

        @Composable
        fun rememberErrorState(): RegistrationErrorState {
            val currentState by state.collectAsState()

            val errorState by remember(
                currentState.hasEmailError,
                currentState.hasPasswordError,
                currentState.validationState.isValid,
                currentState.errorMessage,
            ) {
                derivedStateOf {
                    RegistrationErrorState(
                        hasEmailFieldError = currentState.hasEmailError,
                        hasPasswordError = !currentState.validationState.isValid,
                        errorMessage = currentState.errorMessage,
                    )
                }
            }

            return errorState
        }

        @Composable
        fun rememberRegistrationEmail(): String {
            val state by state.collectAsState()
            val email by remember(state.email) { derivedStateOf { state.email } }

            return email ?: error("No email address was found.")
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
            _state.value =
                currentState.copy(
                    repeatedPassword = input,
                    validationState = currentState.validationState.copy(passwordsMatch = passwordsMatch),
                )
        }

        fun submit() {
            when (_state.value.activeStage) {
                RegistrationStage.Identity -> {
                    navigateLocal(RegistrationStage.Password)
                }

                RegistrationStage.Password -> {
                    requestRegistration()
                }

                else -> {}
            }
        }

        private fun handleNetworkErrorResponse(error: RepositoryError) {
            val errorMsg =
                when (error) {
                    is NetworkError.HttpError if error.code == 400 -> {
                        "Invalid email or password."
                    }

                    is NetworkError.HttpError if error.code == 500 -> {
                        "Registration was not successful. " +
                            "It looks like you did everything right " +
                            "but an error occurred while our server was trying to process your request."
                    }

                    else -> {
                        "Registration was not successful due to an unknown error."
                    }
                }

            dispatchErrorMessage(errorMsg)
        }

        private fun requestRegistration() {
            val currentState = _state.value

            if (!currentState.validationState.isValid ||
                currentState.email.isNullOrEmpty() ||
                currentState.password.isNullOrEmpty() ||
                currentState.repeatedPassword.isNullOrEmpty()
            ) {
                dispatchErrorMessage("The provided password is invalid")
                return
            }

            viewModelScope.launch(ioContext) {
                val response =
                    userManager.register(
                        stage = AuthStage.Password,
                        email = currentState.email,
                        password = currentState.password,
                        repeatedPassword = currentState.repeatedPassword,
                        sessionId = registrationSessionKey,
                    )

                when (response) {
                    is RegistrationResponse.Error -> handleNetworkErrorResponse(response.error)
                    RegistrationResponse.Success -> navigateLocal(RegistrationStage.Verification)
                }
            }
        }

        fun clearError() = _state.update { it.copy(errorMessage = null) }

        fun handleRegistrationSuccess(navOption: RegistrationPostSuccessNavOptions) {
            navigator.navigate { }
        }

        private fun dispatchErrorMessage(message: String) {
            _state.update { it.copy(errorMessage = message) }

            viewModelScope.launch {
                _errorNotificationFlow.emit(
                    ErrorMessage(
                        sourceKey =
                            RegistrationNavDestinationKey.factory(
                                _state.value.activeStage,
                            ),
                        message = message,
                    ),
                )
            }
        }

        override fun onCleared() {
            super.onCleared()
            job.cancel()
        }

        fun navigateLocal(stage: RegistrationStage) {
            navigator.navigate {
                updateStack {
                    it.push(RegistrationNavDestinationKey.factory(stage))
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

            val validationState =
                PasswordValidationState(
                    hasUppercase = hasUppercase,
                    hasLowerCase = hasLowerCase,
                    hasSpecialChar = hasSpecialChar,
                    hasDigit = hasDigit,
                    hasValidLength = hasValidLength,
                    hasNoInvalidChars = hasNoInvalidChars,
                    passwordsMatch = passwordMatches,
                )
            _state.value = currentState.copy(validationState = validationState)
        }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: AuthNavEntryGroup.RegistrationNavEntryGroup,
            ): RegistrationScreenViewModel
        }
    }

data class SignInIdentityState(
    val email: String,
    val emailError: String?,
    val errorMessage: String?,
) {
    val isError get() = emailError != null
}

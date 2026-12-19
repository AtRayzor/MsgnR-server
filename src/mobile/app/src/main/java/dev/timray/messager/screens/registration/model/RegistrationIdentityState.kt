package dev.timray.messager.screens.registration.model

data class RegistrationIdentityState(
    val email: String = "",
    val emailError: String? = null,
) {
    val hasEmailError
        get() = emailError != null
}

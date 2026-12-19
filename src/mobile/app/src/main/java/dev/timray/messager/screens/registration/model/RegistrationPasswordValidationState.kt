package dev.timray.messager.model.auth

data class RegistrationIdentityState(
    val email: String?,
    val emailError: String?,
    val hasEmailError: Boolean,
)

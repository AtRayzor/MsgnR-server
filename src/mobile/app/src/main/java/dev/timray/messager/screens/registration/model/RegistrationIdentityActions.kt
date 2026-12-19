package dev.timray.messager.screens.registration.model

sealed interface RegistrationIdentityActions {
    data class UpdateEmail(
        val email: String,
    ) : RegistrationIdentityActions

    object GoToNext : RegistrationIdentityActions
}

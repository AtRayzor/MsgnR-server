package dev.timray.messager.screens.registration.model

sealed interface RegistrationIdentityIntent {
    data class UpdateEmail(
        val email: String,
    ) : RegistrationIdentityIntent

    object ContinueToNext : RegistrationIdentityIntent
}
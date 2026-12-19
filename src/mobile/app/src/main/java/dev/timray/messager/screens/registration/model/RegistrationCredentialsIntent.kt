package dev.timray.messager.screens.registration.model

sealed interface RegistrationCredentialsAction {
    data class UpdateCredentials(
        val password: String,
        val repeatedPassword: String,
    ) : RegistrationCredentialsAction

    object GoBack : RegistrationCredentialsAction

    object GoToNext : RegistrationCredentialsAction
}

sealed interface RegistrationCredentialsIntent {
    data class UpdatePassword(
        val password: String,
    ) : RegistrationCredentialsIntent

    data class UpdateRepeatedPassword(
        val repeatedPassword: String,
    ) : RegistrationCredentialsIntent

    object GoBack : RegistrationCredentialsIntent

    data class Submit(
        val email: String,
    ) : RegistrationCredentialsIntent
}

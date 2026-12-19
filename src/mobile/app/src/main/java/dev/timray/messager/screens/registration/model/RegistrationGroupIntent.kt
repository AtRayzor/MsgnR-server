package dev.timray.messager.screens.registration.model

import dev.timray.messager.layout.AuthActionsProvider

sealed interface RegistrationGroupIntent {
    object DismissError : RegistrationGroupIntent

    data class UpdateEmail(
        val email: String,
    ) : RegistrationGroupIntent

    data class UpdateCredentials(
        val password: String,
        val repeatedPassword: String,
    ) : RegistrationGroupIntent

    data class SetActions(
        val actionsProvider: AuthActionsProvider<*>,
    )
}

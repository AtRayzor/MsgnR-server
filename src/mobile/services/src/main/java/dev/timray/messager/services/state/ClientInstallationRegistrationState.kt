package dev.timray.messager.services.state

sealed interface ClientInstallationRegistrationState {
    object CheckingRegistration : ClientInstallationRegistrationState

    object Registering : ClientInstallationRegistrationState

    object RegistrationFailed : ClientInstallationRegistrationState

    object RegistrationCompleted : ClientInstallationRegistrationState
}

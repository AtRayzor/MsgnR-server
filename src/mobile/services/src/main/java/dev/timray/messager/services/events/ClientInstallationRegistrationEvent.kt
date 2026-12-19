package dev.timray.messager.services.events

sealed interface ClientInstallationRegistrationEvent : AppEvent {
    object RegistrationCheckSucceeded : ClientInstallationRegistrationEvent

    object RegistrationCheckFailed : ClientInstallationRegistrationEvent

    object RegistrationSucceeded : ClientInstallationRegistrationEvent
}

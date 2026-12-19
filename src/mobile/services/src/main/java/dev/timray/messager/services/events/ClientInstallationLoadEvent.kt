package dev.timray.messager.services.events

sealed interface ClientInstallationLoadEvent : AppEvent {
    object ClientIdNotFound : ClientInstallationLoadEvent

    object CreateClientIdFailed : ClientInstallationLoadEvent

    data class ClientIdFound(
        val clientId: String,
    ) : ClientInstallationLoadEvent
}

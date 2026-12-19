package dev.timray.messager.services.state

sealed interface ClientInstallationLoadState {
    object LoadingClientId : ClientInstallationLoadState

    object ClientIdNotLoaded : ClientInstallationLoadState

    object Error : ClientInstallationLoadState

    data class ClientIdLoaded(
        val clientId: String,
    ) : ClientInstallationLoadState
}

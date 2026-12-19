package dev.timray.messager.services.state

sealed interface ConnectionState {
    object None : ConnectionState

    sealed interface Some : ConnectionState

    object CheckingConnection : Some

    sealed interface Running : Some

    object Disconnected : Running

    sealed interface NetworkConnected : Some

    sealed interface ServerNotAvailable : NetworkConnected

    object ServerConnectionNotChecked : ServerNotAvailable

    object ServerNotFound : ServerNotAvailable, Running

    object ServerAvailable : NetworkConnected, Running
}

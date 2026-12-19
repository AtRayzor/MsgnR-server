package dev.timray.messager.services.connection

sealed interface ApiConnection {
    object NotDetermined : ApiConnection

    object Available : ApiConnection

    object NotAvailable : ApiConnection
}

sealed interface NetworkState {
    object Checking : NetworkState

    object Disconnected : NetworkState

    data class Connected(
        val apiConnection: ApiConnection,
    ) : NetworkState
}

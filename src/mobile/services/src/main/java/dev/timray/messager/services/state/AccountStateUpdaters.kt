package dev.timray.messager.services.state

fun AppState.trySetAsConnected() =
    when (this) {
        is AppState.Error -> this
        is AppState.Loading -> copy(connection = ConnectionState.ServerAvailable)
        is AppState.Running -> copy(connection = ConnectionState.ServerAvailable)
    }

fun AppState.trySetAsDisconnected() =
    when (this) {
        is AppState.Error -> this
        is AppState.Loading -> copy(connection = ConnectionState.Disconnected)
        is AppState.Running -> copy(connection = ConnectionState.Disconnected)
    }

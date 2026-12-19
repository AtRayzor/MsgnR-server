package dev.timray.messager.services.state

import dev.timray.messager.services.connection.ConnectionState

sealed interface AppState {
    val account: AccountState
    val connection: ConnectionState

    data class Loading(
        override val account: AccountState = AccountState.None,
        override val connection: ConnectionState = ConnectionState.None,
    ) : AppState

    data class Running(
        override val account: AccountState.Running,
        override val connection: ConnectionState.Running,
    ) : AppState

    data class Error(
        val message: String,
        val previousRunningState: Running? = null,
    ) : AppState {
        override val account: AccountState
            get() = previousRunningState?.account ?: AccountState.None
        override val connection: ConnectionState
            get() = previousRunningState?.connection ?: ConnectionState.None
    }
}

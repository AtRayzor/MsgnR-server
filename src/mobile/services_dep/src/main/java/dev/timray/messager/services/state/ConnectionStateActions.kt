package dev.timray.messager.services.state

import dev.timray.messager.services.account.ConnectedAccountManager
import dev.timray.messager.services.connection.ConnectionState
import dev.timray.messager.services.connection.ServerMonitor
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class ConnectionStateEntryActions(
    private val serverMonitor: ServerMonitor,
    private val connectedAccountManager: ConnectedAccountManager,
) : AppStateTransitionAction {
    override suspend fun run(state: AppState) =
        suspendCancellableCoroutine { continuation ->
            onEnterConnectionState(state.connection)

            continuation.resume(Unit)
        }

    fun onEnterConnectionState(state: ConnectionState) {
        when (state) {
            ConnectionState.Disconnected -> {
                serverMonitor.stop()
            }

            ConnectionState.ServerAvailable -> {
                connectedAccountManager.start()
            }

            ConnectionState.ServerConnectionNotChecked -> {
                serverMonitor.start()
            }

            ConnectionState.ServerNotFound -> {
            }

            else -> { }
        }
    }
}

class ConnectionStateExitActions(
    private val connectedAccountManager: ConnectedAccountManager,
) : AppStateTransitionAction {
    override suspend fun run(state: AppState) =
        suspendCancellableCoroutine { continuation ->
            onExitConnectionState(state.connection)

            continuation.resume(Unit)
        }

    fun onExitConnectionState(state: ConnectionState) {
        when (state) {
            ConnectionState.None -> {
            }

            ConnectionState.Disconnected -> {}

            ConnectionState.ServerAvailable -> {
                connectedAccountManager.stop()
            }

            ConnectionState.ServerConnectionNotChecked -> {
            }

            ConnectionState.ServerNotFound -> {
            }
        }
    }
}

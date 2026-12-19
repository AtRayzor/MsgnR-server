package dev.timray.messager.services.connection

import kotlinx.coroutines.flow.Flow

interface ConnectionStateStore {
    val connectionStateFlow: Flow<ConnectionState>

    val connectionState: ConnectionState

    fun updateConnectionState(updater: (ConnectionState) -> ConnectionState.Some)

    fun updateConnectionStateIf(
        predicate: (ConnectionState) -> Boolean,
        updater: (ConnectionState) -> ConnectionState.Some,
    )
}

inline fun <reified S : ConnectionState> ConnectionStateStore.updateConnectionStateWhenType(noinline updater: (S) -> ConnectionState.Some) =
    updateConnectionStateIf(predicate = { state -> state::class == S::class }) { state ->
        updater(state as S)
    }

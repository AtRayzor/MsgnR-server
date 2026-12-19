package dev.timray.messager.services.connection

import dev.timray.messager.di.AppCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionStateUpdater
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val networkEventSource: NetworkEventSource,
        private val connectionStateStore: ConnectionStateStore,
    ) {
        private var updaterJob: Job? = null

        fun start() {
            updaterJob = createJob()
        }

        fun stop() {
            updaterJob?.cancel()
            updaterJob = null
        }

        private fun createJob() =
            coroutineScope.launch {
                networkEventSource.eventFlow.collect { event -> handleNetworkEvent(event) }
            }

        private fun handleNetworkEvent(event: NetworkEvent) {
            when (event) {
                NetworkEvent.ConnectionEstablished -> {
                    connectionStateStore.updateConnectionStateIf(predicate = { state ->
                        state is ConnectionState.Disconnected ||
                            state is ConnectionState.None
                    }) {
                        ConnectionState.ServerConnectionNotChecked
                    }
                }

                NetworkEvent.ConnectionNotFound -> {
                    connectionStateStore.updateConnectionStateIf(predicate = { state ->
                        state is ConnectionState.NetworkConnected ||
                            state is ConnectionState.None
                    }) {
                        ConnectionState.Disconnected
                    }
                }

                NetworkEvent.ConnectionLost -> {
                    connectionStateStore.updateConnectionStateWhenType<ConnectionState.NetworkConnected> {
                        ConnectionState.Disconnected
                    }
                }

                NetworkEvent.ServerConnectionCheckFailed -> {
                    connectionStateStore.updateConnectionStateWhenType<ConnectionState.NetworkConnected> {
                        ConnectionState.ServerAvailable
                    }
                }

                NetworkEvent.ServerConnectionCheckPassed -> {
                    connectionStateStore.updateConnectionStateWhenType<ConnectionState.ServerNotAvailable> {
                        ConnectionState.ServerAvailable
                    }
                }
            }
        }
    }

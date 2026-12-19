package dev.timray.messager.services.connection

import dev.timray.messager.services.state.AppEventDispatcher
import dev.timray.messager.services.state.ConnectionEvent
import dev.timray.messager.statetree.builder.doActivity
import dev.timray.messager.statetree.builder.onExit
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.typedStateTree
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject
import javax.inject.Singleton

enum class ConnectionFailureReason {
    NOT_FOUND,
    LOST,
}

sealed interface ConnectionMonitorState {
    object StartMonitoring : ConnectionMonitorState

    data class NoConnection(
        val reason: ConnectionFailureReason,
    ) : ConnectionMonitorState

    sealed interface ConnectionFound : ConnectionMonitorState {
        companion object : ConnectionFound
    }

    object ApiCheckSucceeded : ConnectionFound

    object ApiCheckFailed : ConnectionFound
}

@Singleton
class ConnectionStateTree
    @Inject
    constructor(
        coroutineScope: CoroutineScope,
        private val networkEventSource: NetworkEventSource,
        private val connectionMonitor: ConnectionMonitor,
        private val serverMonitor: ServerMonitor,
        private val appEventDispatcher: AppEventDispatcher,
    ) {
        val stateTree =
            stateTreeFactory(coroutineScope)
                .apply {
                    addEventFlow(networkEventSource.eventFlow)
                }

        private fun stateTreeFactory(coroutineScope: CoroutineScope) =

            typedStateTree<ConnectionMonitorState>(
                coroutineScope = coroutineScope,
                initialState = ConnectionMonitorState.StartMonitoring,
            ) {
                addCompositeState {
                    onTick { Status.RUNNING }

                    onEntry {
                        connectionMonitor.run()
                    }

                    doActivity {
                        eventFlow.filterIsInstance<NetworkEvent>().collect { networkEvent ->
                            updateState {
                                when (networkEvent) {
                                    NetworkEvent.ConnectionEstablished -> {
                                        ConnectionMonitorState.ConnectionFound
                                    }

                                    NetworkEvent.ConnectionLost -> {
                                        ConnectionMonitorState.NoConnection(ConnectionFailureReason.LOST)
                                    }

                                    NetworkEvent.ConnectionNotFound -> {
                                        ConnectionMonitorState.NoConnection(ConnectionFailureReason.NOT_FOUND)
                                    }

                                    NetworkEvent.ServerConnectionCheckFailed -> {
                                        ConnectionMonitorState.ApiCheckFailed
                                    }

                                    NetworkEvent.ServerConnectionCheckPassed -> {
                                        ConnectionMonitorState.ApiCheckSucceeded
                                    }
                                }
                            }
                        }
                    }

                    addSucceeder {
                        addFallback {
                            addCompositeState {
                                onTick {
                                    when (state) {
                                        ConnectionMonitorState.ConnectionFound -> Status.RUNNING
                                        else -> Status.FAILURE
                                    }
                                }

                                onEntry { serverMonitor.start() }

                                onExit { serverMonitor.stop() }

                                addSucceeder {
                                    addRepeater {
                                        startOnFailure()
                                        repeatUntilCount(1)

                                        addFallback {
                                            addLeafState {
                                                onTick {
                                                    when (state) {
                                                        ConnectionMonitorState.ApiCheckSucceeded -> Status.RUNNING
                                                        else -> Status.FAILURE
                                                    }
                                                }

                                                onEntry {
                                                    appEventDispatcher.dispatch(ConnectionEvent.ConnectionConfirmed)
                                                }
                                            }

                                            addLeafState {
                                                onTick {
                                                    when (state) {
                                                        ConnectionMonitorState.ApiCheckFailed -> Status.RUNNING
                                                        else -> Status.FAILURE
                                                    }
                                                }

                                                onEntry {
                                                    appEventDispatcher.dispatch(ConnectionEvent.ConnectionNotFound)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        addLeafState {
                            onTick {
                                when (state) {
                                    is ConnectionMonitorState.NoConnection -> Status.RUNNING
                                    else -> Status.FAILURE
                                }
                            }

                            onEntry {
                                val reason = (state as ConnectionMonitorState.NoConnection).reason
                                when (reason) {
                                    ConnectionFailureReason.NOT_FOUND -> {
                                        appEventDispatcher.dispatch(ConnectionEvent.ConnectionNotFound)
                                    }

                                    ConnectionFailureReason.LOST -> {
                                        appEventDispatcher.dispatch(ConnectionEvent.ConnectionLost)
                                    }
                                }
                            }
                        }
                    }
                }
            }
    }

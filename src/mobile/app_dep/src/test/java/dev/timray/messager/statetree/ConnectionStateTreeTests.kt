package dev.timray.messager.statetree

import dev.timray.messager.services.connection.ConnectionMonitor
import dev.timray.messager.services.connection.ConnectionMonitorState
import dev.timray.messager.services.connection.ConnectionStateTree
import dev.timray.messager.services.connection.NetworkEvent
import dev.timray.messager.services.connection.NetworkEventSource
import dev.timray.messager.services.connection.ServerMonitor
import dev.timray.messager.services.state.AppEventDispatcher
import dev.timray.messager.services.state.ConnectionEvent
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ConnectionStateTreeTests :
    ShouldSpec({
        coroutineTestScope = true

        context("ConnectionStateTree") {
            should("emit connection found event") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val eventChannel = Channel<NetworkEvent>(capacity = Channel.UNLIMITED)
                val eventFlow = eventChannel.consumeAsFlow()
                val networkEventSourceMock = mockk<NetworkEventSource>()
                val connectionMonitorMock = mockk<ConnectionMonitor>()
                val serverMonitorMock = mockk<ServerMonitor>()
                val appEventDispatcherMock = mockk<AppEventDispatcher>()
                var connectionStateTrace: ConnectionMonitorState? = null

                every { networkEventSourceMock.eventFlow } returns eventFlow
                every { connectionMonitorMock.run() }
                every { serverMonitorMock.start() }
                every { serverMonitorMock.stop() }
                every { appEventDispatcherMock.dispatch(ConnectionEvent.ConnectionConfirmed) }

                val connectionStateTree =
                    ConnectionStateTree(
                        coroutineScope = scope,
                        networkEventSource = networkEventSourceMock,
                        connectionMonitor = connectionMonitorMock,
                        serverMonitor = serverMonitorMock,
                        appEventDispatcher = appEventDispatcherMock,
                    )

                val listenerJob =
                    launch {
                        connectionStateTree.stateTree.stateFlow.collect { state ->
                            connectionStateTrace = state
                        }
                    }

                connectionStateTree.stateTree.start()
                testCoroutineScheduler.advanceTimeBy(100.milliseconds)
                delay(105.milliseconds)
                eventChannel.send(NetworkEvent.ConnectionEstablished)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                delay(205.milliseconds)

                connectionStateTrace.shouldBeInstanceOf<ConnectionMonitorState.ConnectionFound>()

                scope.cancel()
            }
        }
    })

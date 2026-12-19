package dev.timray.messager.services.state

import dev.timray.messager.services.connection.ConnectionMonitor
import dev.timray.messager.services.connection.NetworkEvent
import dev.timray.messager.services.connection.NetworkEventSource
import dev.timray.messager.services.connection.ServerMonitor
import dev.timray.messager.services.events.AppEvent
import dev.timray.messager.services.remote.network.ConnectionFailureReason
import dev.timray.messager.services.remote.network.ConnectionMonitorState
import dev.timray.messager.services.remote.network.NetworkStateTreeProvider
import dev.timray.messager.utils.newCoroutineScope
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class NetworkStateTreeTests :
    ShouldSpec({
        coroutineTestScope = true

        context("NetworkStateTreeProvider should run correct behaviors") {
            withData(createTestData()) { (events, expected, emitted) ->
                val scope = newCoroutineScope(testCoroutineScheduler)
                val networkEventSource = mockk<NetworkEventSource>()
                val connectionMonitor = mockk<ConnectionMonitor>()
                val serverMonitor = mockk<ServerMonitor>()
                val appEventDispatcher = mockk<AppEventPublisher>()
                val eventChannel = Channel<NetworkEvent>(capacity = Channel.UNLIMITED)
                val stateTrace = mutableListOf<ConnectionMonitorState>()
                val appEventSlot = slot<AppEvent>()
                var watchJob: Job? = null

                try {
                    every { networkEventSource.subscribeByContext() } returns eventChannel.consumeAsFlow()
                    every { connectionMonitor.run() } returns Unit
                    every { serverMonitor.start() } returns Unit
                    every { serverMonitor.stop() } returns Unit
                    every { appEventDispatcher.publish(capture(appEventSlot)) } returns Unit

                    val provider =
                        NetworkStateTreeProvider(
                            coroutineScope = scope,
                            networkEventSource = networkEventSource,
                            connectionMonitor = connectionMonitor,
                            serverMonitor = serverMonitor,
                            appEventDispatcher = appEventDispatcher,
                        )
                    testCoroutineScheduler.advanceTimeBy(100.milliseconds)
                    delay(105.milliseconds)
                    val stateTree = provider.stateTree

                    watchJob =
                        launch {
                            stateTree.stateFlow.collect { state ->
                                stateTrace.add(state)
                            }
                        }

                    events.forEach { event ->
                        stateTree
                            .send(event)
                        testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                        delay(205.milliseconds)
                    }
                    delay(500.milliseconds)

                    stateTrace shouldContainExactly expected
                    appEventSlot.captured shouldBe emitted
                } finally {
                    networkEventSource.unsubscribeByContext()
                    scope.cancel()
                    watchJob?.cancel()
                }
            }
        }
    }) {
    private data class TestCaseData(
        val dispatchEvents: List<NetworkEvent>,
        val expectedTrace: List<ConnectionMonitorState>,
        val emittedAppEvent: AppEvent,
    )

    private companion object {
        fun createTestData() =
            sequenceOf(
                TestCaseData(
                    dispatchEvents = listOf(NetworkEvent.ConnectionEstablished, NetworkEvent.ServerConnectionCheckPassed),
                    expectedTrace =
                        listOf(
                            ConnectionMonitorState.StartMonitoring,
                            ConnectionMonitorState.ConnectionFound,
                            ConnectionMonitorState.ApiCheckSucceeded,
                        ),
                    emittedAppEvent = ConnectionEvent.ConnectionConfirmed,
                ),
                TestCaseData(
                    dispatchEvents = listOf(NetworkEvent.ConnectionEstablished, NetworkEvent.ServerConnectionCheckFailed),
                    expectedTrace =
                        listOf(
                            ConnectionMonitorState.StartMonitoring,
                            ConnectionMonitorState.ConnectionFound,
                            ConnectionMonitorState.ApiCheckFailed,
                        ),
                    emittedAppEvent = ConnectionEvent.ConnectionNotFound,
                ),
                TestCaseData(
                    dispatchEvents = listOf(NetworkEvent.ConnectionNotFound),
                    expectedTrace =
                        listOf(
                            ConnectionMonitorState.StartMonitoring,
                            ConnectionMonitorState.NoConnection(ConnectionFailureReason.NOT_FOUND),
                        ),
                    emittedAppEvent = ConnectionEvent.ConnectionNotFound,
                ),
            )
    }
}

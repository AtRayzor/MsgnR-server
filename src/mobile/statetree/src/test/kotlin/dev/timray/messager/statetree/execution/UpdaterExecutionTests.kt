package dev.timray.messager.statetree.execution

import dev.timray.messager.statetree.model.BinaryStatus
import dev.timray.messager.statetree.model.ConditionImpl
import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.TransitionStatus
import dev.timray.messager.statetree.model.TreeContextImpl
import dev.timray.messager.statetree.model.UpdaterCollectionScope
import dev.timray.messager.statetree.model.UpdaterImpl
import dev.timray.messager.statetree.newCoroutineScope
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

class UpdaterExecutionTests :
    ShouldSpec({
        coroutineTestScope = true

        context("Updater") {

            should("correctly apply state update") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val collectionScope = UpdaterCollectionScope<Event, String>()
                val initialState = "It has been"
                val eventTrace = mutableListOf<Event>()
                val node =
                    UpdaterImpl<Event, String>(
                        name = "TEST_UPDATER",
                        child =
                            ConditionImpl(
                                name = null,
                                onTick = { BinaryStatus.SUCCESS },
                            ),
                        handler = {
                            onEvent(TestEvent) {
                                update { "$state updated." }
                            }
                        },
                    )

                val eventDispatcher: (Event) -> Unit = { event ->
                    eventTrace.add(event)
                }
                val eventChannel = Channel<Event>(capacity = Channel.BUFFERED)

                val context =
                    TreeContextImpl(
                        stateFlow = MutableStateFlow(initialState),
                        event = TestEvent,
                        coroutineScope = scope,
                        transitionStatus = TransitionStatus.NONE,
                        eventDispatcher = eventDispatcher,
                        parameters = emptySequence(),
                        services = emptyMap(),
                        eventFlow = eventChannel.consumeAsFlow().distinctUntilChanged(),
                        emitStateCallback = {},
                    )

                with(context) {
                    node.tick()
                    node.handleAfterTick()
                    node.transition()
                }
                testCoroutineScheduler.advanceUntilIdle()

                eventChannel.send(TestEvent)
                testCoroutineScheduler.advanceTimeBy(500.milliseconds)
                scope.cancel()

                context.stateFlow.value shouldBe "It has been updated."
            }
        }
    }) {
    private object TestEvent : Event
}

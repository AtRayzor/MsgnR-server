package dev.timray.messager.statetree.integration

import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.newCoroutineScope
import dev.timray.messager.statetree.typedStateTree
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class StateEmissionTests :
    ShouldSpec({
        coroutineTestScope = true

        context("StateTree") {
            should("Should emit updated state") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val stateTree =
                    typedStateTree(name = "TEST_TREE", coroutineScope = scope, initialState = TestTraceState()) {
                        addLeafState {
                            onTick { Status.RUNNING }

                            onEntry {
                                updateState { current -> current.copy(n = current.n + 1) }
                            }
                        }
                    }
                var testTrace: TestTraceState? = null
                val listenerJob =
                    launch {
                        stateTree
                            .stateFlow
                            .collect { trace -> testTrace = trace }
                    }

                stateTree.start()
                testCoroutineScheduler.advanceTimeBy(300.milliseconds)
                delay(310.milliseconds)

                testTrace.shouldBeInstanceOf<TestTraceState> { trace ->
                    trace.n shouldBe 1
                }

                listenerJob.cancel()
                scope.cancel()
            }
        }
    }) {
    private data class TestTraceState(
        val n: Int = 0,
    )
}

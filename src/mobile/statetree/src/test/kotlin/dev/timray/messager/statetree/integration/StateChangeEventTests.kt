package dev.timray.messager.statetree.integration

import dev.timray.messager.statetree.execution.TreeRunner
import dev.timray.messager.statetree.execution.TreeRunnerTestTraces
import dev.timray.messager.statetree.model.DefaultLeafState
import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.InternalRootNode
import dev.timray.messager.statetree.model.InternalSequence
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.newCoroutineScope
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlin.time.Duration.Companion.milliseconds

class StateChangeEventTests :
    ShouldSpec({
        coroutineTestScope = true

        context("TreeRunner") {
            should("Dispatch state change event") {
                val job = Job()
                val inputEventTrace = mutableListOf<Event>()
                val executedEventTrace = mutableListOf<Event>()
                val scope = newCoroutineScope(testCoroutineScheduler)
                val root = createRoot()
                val testTraces =
                    TreeRunnerTestTraces(
                        inputEventTraceCallback = { event ->
                            inputEventTrace.add(event)
                        },
                        executedEventTraceCallback = { event ->
                            executedEventTrace.add(event)
                            job.complete()
                        },
                    )
                val treeRunner =
                    TreeRunner(
                        root = root,
                        initial = TestState(),
                        scope = scope,
                        testTraces = testTraces,
                    )

                treeRunner.start()
                job.join()
                testCoroutineScheduler.advanceTimeBy(300.milliseconds)

                testTraces.tickCount shouldBe 2
                inputEventTrace shouldHaveSize 0
                executedEventTrace shouldHaveSize 1
                treeRunner.state.value.shouldBeInstanceOf<TestState> { testState ->
                    testState.value shouldBe 1
                }

                scope.cancel()
            }
        }
    }) {
    internal data class TestState(
        val value: Int = 0,
    )

    private companion object {
        fun createRoot(): InternalRootNode {
            val initialState =
                DefaultLeafState<TestState>(name = null, onTickBehavior = {
                    Status.RUNNING
                }, entryBehavior = {
                    updateState { current -> current.copy(value = current.value + 1) }
                })
            val sequenceNode = InternalSequence(name = null, children = listOf(initialState))

            return dev.timray.messager.statetree.model
                .createRoot<String>(sequenceNode)
        }
    }
}

package dev.timray.messager.statetree.execution

/*class ParallelTests :
    ShouldSpec({
        coroutineTestScope = true

        context("Parallel should halt when one or more children halt") {
            withData(
                sequenceOf(
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.FAILURE
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.RUNNING
                                }),
                            ),
                        expectedStatus = Status.FAILURE,
                    ),
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.SUCCESS
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.RUNNING
                                }),
                            ),
                        expectedStatus = Status.SUCCESS,
                    ),
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.SUCCESS
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.FAILURE
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.RUNNING
                                }),
                            ),
                        expectedStatus = Status.FAILURE,
                    ),
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.RUNNING
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.RUNNING
                                }),
                            ),
                        expectedStatus = Status.RUNNING,
                    ),
                ),
            ) { (states, expected) ->
                val scope = newCoroutineScope(testCoroutineScheduler)
                states.forEach { state ->
                    state.status = Status.RUNNING
                }
                val parallel = InternalParallel(states.toList())
                val context =
                    NodeTickTraceContextImpl<String, NodeBase>(coroutineScope = scope, state = "EMPTY_STATE", event = TriggerEvent)
                val returnedStatus =
                    with(context) {
                        parallel.tick()
                    }
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                delay(205.milliseconds)

                scope.cancel()

                returnedStatus shouldBe expected
            }
        }
    }) {
    private object TriggerEvent : Event

    private data class TestItem(
        val leaves: Sequence<DefaultLeafState<String>>,
        val expectedStatus: Status,
    )
}*/

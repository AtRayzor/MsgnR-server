package dev.timray.messager.statetree.execution

/*class ParallelAllTests :
    ShouldSpec({
        coroutineTestScope = true

        context("ParallelAll should halt when only when all children halt") {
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
                        expectedStatus = Status.RUNNING,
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
                        expectedStatus = Status.RUNNING,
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
                        expectedStatus = Status.RUNNING,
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
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.FAILURE
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.FAILURE
                                }),
                            ),
                        expectedStatus = Status.FAILURE,
                    ),
                    TestItem(
                        leaves =
                            sequenceOf(
                                DefaultLeafState(onTickBehavior = {
                                    Status.FAILURE
                                }),
                                DefaultLeafState(onTickBehavior = {
                                    Status.SUCCESS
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
                                    Status.SUCCESS
                                }),
                            ),
                        expectedStatus = Status.SUCCESS,
                    ),
                ),
            ) { (states, expected) ->
                val scope = newCoroutineScope(testCoroutineScheduler)
                states.forEach { state ->
                    state.status = Status.RUNNING
                }
                val parallel = InternalParallelAll(states.toList())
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

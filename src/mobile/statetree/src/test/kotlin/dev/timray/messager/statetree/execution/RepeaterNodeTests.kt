package dev.timray.messager.statetree.execution

/*class RepeaterNodeTests :
    ShouldSpec({

        context("RepeaterNode starts on specified status") {
            withData(
                sequenceOf(
                    RepeaterStartedTestData(startStatus = Status.SUCCESS, repeatStarted = RepeatStarted.ALWAYS),
                    RepeaterStartedTestData(startStatus = Status.SUCCESS, repeatStarted = RepeatStarted.ON_SUCCESS),
                    RepeaterStartedTestData(startStatus = Status.SUCCESS, repeatStarted = RepeatStarted.ON_SUCCESS),
                    RepeaterStartedTestData(startStatus = Status.SUCCESS, repeatStarted = RepeatStarted.ON_SUCCESS),
                    RepeaterStartedTestData(startStatus = Status.RUNNING, repeatStarted = RepeatStarted.ON_NOT_SUCCESS),
                    RepeaterStartedTestData(startStatus = Status.SUCCESS, repeatStarted = RepeatStarted.ON_NOT_RUNNING),
                    RepeaterStartedTestData(startStatus = Status.RUNNING, repeatStarted = RepeatStarted.ON_NOT_FAILURE),
                ),
            ) { (status, repeatStarted) ->
                val scope = newCoroutineScope()
                val triggerMap = mapOf(TriggerEvent to status)
                val connectedState =
                    DefaultLeafState<String> {
                        triggerMap[event] ?: Status.SUCCESS
                    }
                var repeaterTrace = 0

                connectedState.status = Status.RUNNING
                val fallback = InternalFallback(children = listOf(connectedState))
                val repeaterNode = Repeater(child = fallback, started = repeatStarted)
                val context =
                    NodeTickTraceContextImpl<String, NodeBase>(
                        state = "Test",
                        event = TriggerEvent,
                        coroutineScope = scope,
                        captureAfterTickTrace = {
                            if (this !is LeafState) {
                                return@NodeTickTraceContextImpl
                            }
                            repeaterTrace++
                        },
                    )

                with(context) {
                    repeaterNode.tick()
                }

                scope.cancel()

                repeaterTrace shouldBe 3
            }

            context("RepeaterNode continues repeating until specified") {
                withData(
                    sequenceOf(
                        RepeaterStoppedTestData(
                            sequenceOf(Status.RUNNING, Status.RUNNING, Status.SUCCESS),
                            ContinueRepeating.UntilCount(2),
                        ),
                        RepeaterStoppedTestData(
                            sequenceOf(Status.RUNNING, Status.RUNNING, Status.FAILURE),
                            ContinueRepeating.UntilStatus(Status.FAILURE),
                        ),
                        RepeaterStoppedTestData(
                            sequenceOf(Status.FAILURE, Status.FAILURE, Status.RUNNING),
                            ContinueRepeating.UntilStatus(Status.RUNNING),
                        ),
                        RepeaterStoppedTestData(
                            sequenceOf(Status.RUNNING, Status.RUNNING, Status.FAILURE),
                            ContinueRepeating.UntilStatusOrCount(Status.SUCCESS, n = 2),
                        ),
                        RepeaterStoppedTestData(
                            sequenceOf(Status.RUNNING, Status.RUNNING, Status.FAILURE),
                            ContinueRepeating.UntilStatusOrCount(Status.FAILURE, n = 4),
                        ),
                        RepeaterStoppedTestData(
                            sequenceOf(Status.RUNNING, Status.RUNNING, Status.SUCCESS),
                            ContinueRepeating.UntilStatusOrCount(Status.FAILURE, n = 2),
                        ),
                    ),
                ) { (sequence, continueUntil) ->
                    val scope = newCoroutineScope()
                    val iterator = sequence.iterator()

                    val connectedState =
                        DefaultLeafState<String> {
                            iterator.next()
                        }
                    var repeaterTrace = 0

                    connectedState.status = Status.RUNNING
                    val fallback = InternalFallback(children = listOf(connectedState))
                    val repeaterNode = Repeater(child = fallback, continueRepeating = continueUntil)
                    val context =
                        NodeTickTraceContextImpl<String, NodeBase>(
                            state = "Test",
                            event = TriggerEvent,
                            coroutineScope = scope,
                            captureAfterTickTrace = {
                                if (this !is LeafState) {
                                    return@NodeTickTraceContextImpl
                                }
                                repeaterTrace++
                            },
                        )

                    with(context) {
                        repeaterNode.tick()
                    }

                    scope.cancel()

                    repeaterTrace shouldBe 3
                }
            }
        }
    }) {
    private data class RepeaterStartedTestData(
        val startStatus: Status,
        val repeatStarted: RepeatStarted,
    )

    private data class RepeaterStoppedTestData(
        val statusSequence: Sequence<Status>,
        val repeatUntil: ContinueRepeating,
    )

    private data class TickTestTrace(
        var count: Int = 0,
    )

    object TriggerEvent : Event

    object ConnectionFound : Event

    object ConnectionLost : Event
}*/

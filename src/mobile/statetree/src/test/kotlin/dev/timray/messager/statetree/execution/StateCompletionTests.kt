package dev.timray.messager.statetree.execution

/*class StateCompletionTests :
    ShouldSpec({
        coroutineTestScope = true

        context("LeafState") {
            should("trigger CompletionEvent upon ") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val state =
                    DefaultLeafState<String>(
                        onTickBehavior = { Status.RUNNING },
                        doBehavior = {
                            delay(20.milliseconds)
                            CompletionStatus.DEFAULT
                        },
                        exitBehavior = { CompletionStatus.DEFAULT },
                    )
                val dispatchedEventTrace = mutableListOf<Event>()

                var context =
                    TreeContextImpl(
                        stateFlow = MutableStateFlow("TEST_STATE"),
                        coroutineScope = scope,
                        eventDispatcher = { event ->
                            dispatchedEventTrace.add(event)
                        },
                    )

                state.status = null

                val initialReturnedStatus =
                    with(context.asInternal().setEvent(TriggerEvent)) {
                        state.tick()
                    }
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)

                initialReturnedStatus shouldBe Status.RUNNING
                state.status.shouldBeNull()
                state.cachedStatus shouldBe Status.RUNNING
                state.transitionStatus shouldBe TransitionStatus.ENTERING

                with(context.asInternal().markAsEntering()) {
                    state.transition()
                }

                testCoroutineScheduler.advanceTimeBy(300.milliseconds)

                dispatchedEventTrace shouldHaveSize 1
                dispatchedEventTrace[0].shouldBeInstanceOf<CompletionEvent> { event ->
                    event.status shouldBe CompletionStatus.DEFAULT
                }
                state.status shouldBe Status.RUNNING
                state.cachedStatus.shouldBeNull()
                state.transitionStatus shouldBe TransitionStatus.NONE

                val returnedStatus =
                    with(context.setEvent(dispatchedEventTrace[0])) {
                        state.tick()
                    }
                testCoroutineScheduler.advanceTimeBy(300.milliseconds)

                returnedStatus shouldBe Status.SUCCESS
                state.status shouldBe Status.RUNNING
                state.cachedStatus shouldBe Status.SUCCESS
                state.transitionStatus shouldBe TransitionStatus.EXITING

                with(context) {
                    state.transition()
                }
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)

                dispatchedEventTrace shouldHaveSize 2
                dispatchedEventTrace[0].shouldBeInstanceOf<CompletionEvent> { event ->
                    event.status shouldBe CompletionStatus.DEFAULT
                }
                dispatchedEventTrace[0].shouldBeInstanceOf<CompletionEvent> { event ->
                    event.status shouldBe CompletionStatus.DEFAULT
                }
                state.status shouldBe Status.SUCCESS
                state.cachedStatus.shouldBeNull()
                state.transitionStatus shouldBe TransitionStatus.NONE

                scope.cancel()
            }
        }
    }) {
    private object TriggerEvent : Event
}*/

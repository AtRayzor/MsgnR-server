package dev.timray.messager.statetree.execution

/*class StateBehaviorTests :
    ShouldSpec({
        coroutineTestScope = true

        context("TreeRunner") {
            should("should run entry and exit behaviors") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val entryTrace = CompletableDeferred<EntryTrace?>()
                val exitTrace = CompletableDeferred<ExitTrace?>()

                val rootNode =
                    createRootWithUnNestedLeaves(
                        onEntry = {
                            if (entryTrace.isCompleted) {
                                return@createRootWithUnNestedLeaves
                            }

                            entryTrace.complete(EntryTrace)
                        },
                        onExit = {
                            if (exitTrace.isCompleted) {
                                return@createRootWithUnNestedLeaves CompletionStatus.DEFAULT
                            }

                            exitTrace.complete(ExitTrace)
                            CompletionStatus.DEFAULT
                        },
                    )

                val runner =
                    TreeRunner(
                        root = rootNode,
                        initial = "TEST_CONTEXT",
                        scope = scope,
                    )

                /*launch {
                    delay(300.milliseconds)
                    entryTrace.complete(null)
                }*/

                runner.start()
                testCoroutineScheduler.advanceTimeBy(350.milliseconds)
                delay(355.milliseconds)

                /*launch {
                    delay(300.milliseconds)
                    exitTrace.complete(null)
                }*/

                runner.send(ConnectionFound)
                testCoroutineScheduler.advanceTimeBy(350.milliseconds)
                delay(355.milliseconds)

                entryTrace.await() shouldBe EntryTrace
                exitTrace.await() shouldBe ExitTrace

                scope.cancel()
            }

            should("should run nested entry and exit behaviors") {
                val scope = newCoroutineScope(testCoroutineScheduler)
                val parentEntryTrace = CompletableDeferred<ParentEntryTrace?>()
                val parentExitTrace = CompletableDeferred<ParentExitTrace?>()
                val childEntryTrace = CompletableDeferred<ChildEntryTrace?>()
                val childExitTrace = CompletableDeferred<ChildExitTrace?>()

                val rootNode =
                    createRootWithNestedStates(
                        parentOnEntry = {
                            if (parentEntryTrace.isCompleted) {
                                return@createRootWithNestedStates
                            }

                            parentEntryTrace.complete(ParentEntryTrace(count = ++count))
                        },
                        parentOnExit = {
                            if (parentExitTrace.isCompleted) {
                                return@createRootWithNestedStates
                            }

                            parentExitTrace.complete(ParentExitTrace(++count))
                        },
                        childOnEntry = {
                            if (childEntryTrace.isCompleted) {
                                return@createRootWithNestedStates
                            }

                            childEntryTrace.complete(ChildEntryTrace(++count))
                        },
                        childOnExit = {
                            if (childExitTrace.isCompleted) {
                                return@createRootWithNestedStates
                            }

                            childExitTrace.complete(ChildExitTrace(++count))
                        },
                    )

                val runner =
                    TreeRunner(
                        root = rootNode,
                        initial = OrdinalTraceContext(),
                        scope = scope,
                    )

                /*launch {
                    delay(300.milliseconds)
                    entryTrace.complete(null)
                }*/

                try {
                    runner.start()
                    testCoroutineScheduler.advanceTimeBy(350.milliseconds)
                    delay(355.milliseconds)

                    /*launch {
                        delay(300.milliseconds)
                        exitTrace.complete(null)
                    }*/

                    runner.send(ConnectionFound)
                    testCoroutineScheduler.advanceTimeBy(350.milliseconds)
                    runner.send(ConnectionLost)
                    testCoroutineScheduler.advanceTimeBy(350.milliseconds)
                    delay(705.milliseconds)

                    val parentEntryTraceValue = parentEntryTrace.await()
                    parentEntryTraceValue shouldBe ParentEntryTrace(1)
                    childEntryTrace.await() shouldBe ChildEntryTrace(2)
                    childExitTrace.await() shouldBe ChildExitTrace(3)
                    parentExitTrace.await() shouldBe ParentExitTrace(4)
                } finally {
                    scope.cancel()
                }
            }

            should("run onExit and onEnter in the correct order") {
                var scope = newCoroutineScope(testCoroutineScheduler)
                val initialStateOnEntryTrace = CompletableDeferred<InitialStateEntryTrace?>()
                val initialStateOnExitTrace = CompletableDeferred<InitialStateExitTrace?>()
                val connectedStateOnEntryTrace = CompletableDeferred<ConnectedStateEntryTrace?>()
                val connectedStateOnExitTrace = CompletableDeferred<ConnectedStateExitTrace?>()
                var rootNode =
                    createRootWithSiblings(
                        initialStateOnEntry = {
                            initialStateOnEntryTrace.complete(InitialStateEntryTrace(++count))
                        },
                        initialStateOnExit = {
                            initialStateOnExitTrace.complete(InitialStateExitTrace(++count))
                        },
                        connectedStateOnEntry = {

                            connectedStateOnEntryTrace.complete(ConnectedStateEntryTrace(++count))
                        },
                        connectedStateOnExit = {
                        },
                    )
                var treeRunner = TreeRunner(root = rootNode, initial = OrdinalTraceContext(), scope = scope)

                treeRunner.start()
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                treeRunner.send(ConnectionFound)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)

                val stateNodes = (rootNode.child.child as ControlNodeBase).children.filterIsInstance<LeafState>()
                val initialState = stateNodes[0]
                val connectedState = stateNodes[1]

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialState.status shouldBe Status.FAILURE
                connectedState.status shouldBe Status.RUNNING

                treeRunner.send(ConnectionLost)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                val disconnectedState = stateNodes[2]

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialState.status shouldBe Status.FAILURE
                connectedState.status shouldBe Status.FAILURE
                disconnectedState.status shouldBe Status.RUNNING

                scope.cancel()
            }
        }
    }) {
    private object EntryTrace

    private object ExitTrace

    private data class ParentEntryTrace(
        val count: Int = 0,
    )

    private data class ParentExitTrace(
        val count: Int = 0,
    )

    private data class ChildEntryTrace(
        val count: Int = 0,
    )

    private data class ChildExitTrace(
        val count: Int = 0,
    )

    private data class InitialStateEntryTrace(
        val count: Int = 0,
    )

    private data class InitialStateExitTrace(
        val count: Int = 0,
    )

    private data class ConnectedStateEntryTrace(
        val count: Int = 0,
    )

    private data class ConnectedStateExitTrace(
        val count: Int = 0,
    )

    private data class OrdinalTraceContext(
        var count: Int = 0,
    )

    private object ConnectionLost : Event

    private object ConnectionFound : Event

    object RootNodeId

    object FallbackNodeId

    object InitialState

    object ConnectedStateId

    object DisconnectedStateId

    private companion object {
        fun createRootWithUnNestedLeaves(
            onEntry: () -> Unit,
            onExit: () -> CompletionStatus,
        ): InternalRootNode {
            val initialState =
                DefaultLeafState<String>(
                    onTickBehavior = {
                        if (event == null) Status.RUNNING else Status.FAILURE
                    },
                    entryBehavior = {
                        onEntry()
                    },
                    exitBehavior = {
                        onExit()
                    },
                )
            val connectedState =
                DefaultLeafState<OrdinalTraceContext>(onTickBehavior = {
                    when (event) {
                        ConnectionFound -> {
                            Status.RUNNING
                        }

                        else -> {
                            Status.FAILURE
                        }
                    }
                })
            val sequenceNode = InternalFallback(children = listOf(initialState, connectedState))

            return createRoot<String>(sequenceNode)
        }

        fun createRootWithSiblings(
            initialStateOnEntry: OrdinalTraceContext.() -> Unit,
            initialStateOnExit: OrdinalTraceContext.() -> Unit,
            connectedStateOnEntry: OrdinalTraceContext.() -> Unit,
            connectedStateOnExit: OrdinalTraceContext.() -> Unit,
        ): InternalRootNode {
            val initialState =
                DefaultLeafState<OrdinalTraceContext>(
                    onTickBehavior = {
                        if (event == null) Status.RUNNING else Status.FAILURE
                    },
                    entryBehavior = {
                        with(state) { initialStateOnEntry() }
                    },
                    exitBehavior = {
                        with(state) {
                            initialStateOnExit()
                            CompletionStatus.DEFAULT
                        }
                    },
                )
            val connectedState =
                DefaultLeafState<OrdinalTraceContext>(
                    onTickBehavior = {
                        if (event ==
                            ConnectionFound
                        ) {
                            Status.RUNNING
                        } else {
                            Status.FAILURE
                        }
                    },
                    entryBehavior = {
                        with(state) { connectedStateOnEntry() }
                    },
                    exitBehavior = {
                        with(state) {
                            connectedStateOnExit()
                            CompletionStatus.DEFAULT
                        }
                    },
                )
            val disconnectedState =
                DefaultLeafState<OrdinalTraceContext>(onTickBehavior = {
                    if (event ==
                        ConnectionLost
                    ) {
                        Status.RUNNING
                    } else {
                        Status.FAILURE
                    }
                })
            val fallbackNode = InternalFallback(children = listOf(initialState, connectedState, disconnectedState))

            return createRoot<OrdinalTraceContext>(fallbackNode)
        }

        fun createRootWithNestedStates(
            parentOnEntry: OrdinalTraceContext.() -> Unit,
            parentOnExit: OrdinalTraceContext.() -> Unit,
            childOnEntry: OrdinalTraceContext.() -> Unit,
            childOnExit: OrdinalTraceContext.() -> Unit,
        ): InternalRootNode {
            val initialState =
                DefaultLeafState<OrdinalTraceContext>(
                    onTickBehavior = {
                        if (event == null) Status.RUNNING else Status.SUCCESS
                    },
                )

            val authorizingState =
                DefaultLeafState<OrdinalTraceContext>(
                    onTickBehavior = { Status.RUNNING },
                    entryBehavior = {
                        with(state) { childOnEntry() }
                        CompletionStatus.DEFAULT
                    },
                    exitBehavior = {
                        with(state) { childOnExit() }
                        CompletionStatus.DEFAULT
                    },
                )
            val sequence = InternalFallback(children = listOf(authorizingState))
            val connectedState =
                DefaultCompositeState<OrdinalTraceContext>(
                    child = sequence,
                    onTickBehavior = {
                        if (event == ConnectionFound) {
                            Status.RUNNING
                        } else {
                            Status.SUCCESS
                        }
                    },
                    entryBehavior = { with(state) { parentOnEntry() } },
                    exitBehavior = {
                        with(state) { parentOnExit() }
                        CompletionStatus.DEFAULT
                    },
                )

            val disconnectedState =
                DefaultLeafState<String>(
                    onTickBehavior = {
                        when (event) {
                            ConnectionLost -> {
                                Status.RUNNING
                            }

                            else -> {
                                Status.FAILURE
                            }
                        }
                    },
                )

            val sequenceNode = InternalSequence(children = listOf(initialState, connectedState, disconnectedState))

            return createRoot<OrdinalTraceContext>(sequenceNode)
        }
    }
}*/

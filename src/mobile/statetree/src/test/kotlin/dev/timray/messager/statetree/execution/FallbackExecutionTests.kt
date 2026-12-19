package dev.timray.messager.statetree.execution

/*class FallbackExecutionTests :
    ShouldSpec({
        coroutineTestScope = true

        context("TreeRunner") {
            should("starts successfully") {
                var scope = newCoroutineScope(testCoroutineScheduler)
                var rootNode = createRootNode()
                var treeRunner = TreeRunner(root = rootNode, initial = "EmptyState", scope = scope)

                treeRunner.start()
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                //var initialNode = (rootNode.child.child as ControlNodeBase).children.filterIsInstance<LeafState>().first()
                scope.cancel()

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                //initialNode.status shouldBe Status.RUNNING
            }

            should("run successfully change states") {
                var scope = newCoroutineScope(testCoroutineScheduler)
                var rootNode = createRootNode()
                var treeRunner = TreeRunner(root = rootNode, initial = "EmptyState", scope = scope)

                treeRunner.start()
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                treeRunner.send(ConnectionFound)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                delay(405.milliseconds)

                val stateNodes = (rootNode.child as ControlNodeBase).children.filterIsInstance<LeafState>()
                val initialState = stateNodes[0]
                val connectedState = stateNodes[1]

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialState.status shouldBe Status.FAILURE
                connectedState.status shouldBe Status.RUNNING

                treeRunner.send(ConnectionLost)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                delay(205.milliseconds)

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
    private object InitializationEvent : Event

    private object ConnectionLost : Event

    private object ConnectionFound : Event

    object RootNodeId

    object FallbackNodeId

    object InitialState

    object ConnectedStateId

    object DisconnectedStateId

    private companion object {
        fun createRootNode(): InternalRootNode {
            val initialState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event == null) Status.RUNNING else Status.FAILURE
                })
            val connectedState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event ==
                        ConnectionFound
                    ) {
                        Status.RUNNING
                    } else {
                        Status.FAILURE
                    }
                })
            val disconnectedState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event ==
                        ConnectionLost
                    ) {
                        Status.RUNNING
                    } else {
                        Status.FAILURE
                    }
                })
            val fallbackNode = InternalFallback(children = listOf(initialState, connectedState, disconnectedState))

            return createRoot<String>(fallbackNode)
        }
    }
}*/

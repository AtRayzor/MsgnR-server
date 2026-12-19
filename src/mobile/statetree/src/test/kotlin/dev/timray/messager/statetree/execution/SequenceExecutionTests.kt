package dev.timray.messager.statetree.execution

/*class SequenceExecutionTests :
    ShouldSpec({
        coroutineTestScope = true

        context("TreeRunner") {
            should("starts successfully") {
                var scope = newCoroutineScope(testCoroutineScheduler)
                var rootNode = createRoot()
                var treeRunner = TreeRunner(root = rootNode, initial = "EmptyState", scope = scope)

                treeRunner.start()
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                var initialNode = (rootNode.child.child as ControlNodeBase).children.filterIsInstance<LeafState>().first()

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialNode.status shouldBe Status.RUNNING

                scope.cancel()
            }

            should("run successfully change states") {
                var scope = newCoroutineScope(testCoroutineScheduler)
                var rootNode = createRoot()
                var treeRunner = TreeRunner(root = rootNode, initial = "EmptyState", scope = scope)

                treeRunner.start()
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                treeRunner.send(ConnectionFound)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)

                val stateNodes = (rootNode.child.child as ControlNodeBase).children.filterIsInstance<LeafState>()
                val initialState = stateNodes[0]
                val connectedState = stateNodes[1]

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialState.status shouldBe Status.SUCCESS
                connectedState.status shouldBe Status.RUNNING

                treeRunner.send(ConnectionLost)
                testCoroutineScheduler.advanceTimeBy(200.milliseconds)
                val disconnectedState = stateNodes[2]

                rootNode.status shouldBe Status.RUNNING
                rootNode.child.status shouldBe Status.RUNNING
                initialState.status shouldBe Status.SUCCESS
                connectedState.status shouldBe Status.SUCCESS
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
        fun createRoot(): InternalRootNode {
            val initialState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event == null) Status.RUNNING else Status.SUCCESS
                })
            val connectedState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event ==
                        ConnectionFound
                    ) {
                        Status.RUNNING
                    } else {
                        Status.SUCCESS
                    }
                })
            val disconnectedState =
                DefaultLeafState<String>(onTickBehavior = {
                    if (event ==
                        ConnectionLost
                    ) {
                        Status.RUNNING
                    } else {
                        Status.SUCCESS
                    }
                })
            val sequenceNode = InternalSequence(children = listOf(initialState, connectedState, disconnectedState))

            return dev.timray.messager.statetree.model
                .createRoot<String>(sequenceNode)
        }
    }
}*/

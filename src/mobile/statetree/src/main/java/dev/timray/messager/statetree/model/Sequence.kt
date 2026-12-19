package dev.timray.messager.statetree.model

sealed interface Sequence : ControlNode

internal class InternalSequence(
    name: Any?,
    children: List<Node>,
) : SynchronousControlNode(name = name, children = children),
    Sequence {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status {
        children
            .drop(currentIndex)
            .filterIsInstance<NodeBase>()
            .forEachIndexed { index, node ->
                when (val newStatus = node.tick()) {
                    Status.FAILURE -> {
                        currentIndex = 0

                        return Status.FAILURE
                    }

                    Status.RUNNING -> {
                        return Status.RUNNING
                    }

                    Status.SUCCESS -> {
                        currentIndex = index + 1
                    }
                }
            }

        currentIndex = 0

        return Status.SUCCESS
    }
}

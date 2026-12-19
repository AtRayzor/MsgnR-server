package dev.timray.messager.statetree.model

sealed interface Fallback : ControlNode

internal class InternalFallback(
    name: Any?,
    children: List<Node>,
) : SynchronousControlNode(name = name, children = children),
    Fallback {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status {
        children
            .drop(currentIndex)
            .forEachIndexed { index, node ->
                when (val newStatus = (node as NodeBase).tick()) {
                    Status.SUCCESS -> {
                        currentIndex = 0

                        return Status.SUCCESS
                    }

                    Status.RUNNING -> {
                        return Status.RUNNING
                    }

                    Status.FAILURE -> {
                        return@forEachIndexed
                    }
                }
            }

        currentIndex = 0

        return Status.FAILURE
    }
}

package dev.timray.messager.statetree.model

internal class InternalReactiveFallback(
    name: Any?,
    children: List<Node>,
) : ReactiveControlNode(
        name = name,
        children = children,
    ),
    ReactiveSequence {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status {
        children.forEachIndexed { index, node ->
            (node as NodeBase)
                .tick()
                .also { updatedStatus ->
                    if (updatedStatus != Status.FAILURE) {
                        haltAfter(index)

                        return updatedStatus
                    }
                }
        }

        return Status.FAILURE
    }
}

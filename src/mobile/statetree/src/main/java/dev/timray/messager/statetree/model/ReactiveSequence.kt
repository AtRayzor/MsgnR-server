package dev.timray.messager.statetree.model

sealed interface ReactiveSequence : ControlNode

internal class InternalReactiveSequence(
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
            val newStatus = (node as NodeBase).tick()
            if (newStatus != Status.SUCCESS) {
                haltAfter(index)

                return newStatus
            }
        }
        return Status.SUCCESS
    }
}

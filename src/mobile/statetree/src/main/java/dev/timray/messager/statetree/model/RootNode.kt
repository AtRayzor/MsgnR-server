package dev.timray.messager.statetree.model

sealed interface RootNode : DecoratorNode

internal class InternalRootNode(
    name: Any?,
    override val child: Node,
) : DecoratorNodeBase(name),
    RootNode {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        child
            .asBase()
            .tick()
            .let { childStatus ->
                if (context.event != TerminateTreeEvent) {
                    child
                        .asBase()
                        .apply {
                            cachedStatus = Status.RUNNING
                        }

                    Status.RUNNING
                }

                childStatus
            }
}

internal fun <S : Any> createRoot(
    controlNode: DecoratorOrControlNode,
    name: Any? = null,
): InternalRootNode {
    val rootState = RootState<S>(name, controlNode, BinaryStatus.FAILURE)

    return InternalRootNode(name = name, child = rootState)
}

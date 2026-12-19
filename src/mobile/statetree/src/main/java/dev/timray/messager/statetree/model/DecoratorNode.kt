package dev.timray.messager.statetree.model

sealed interface DecoratorNode : DecoratorOrControlNode {
    val child: Node
}

abstract class DecoratorNodeBase(
    name: Any?,
) : NodeBase(name = name),
    DecoratorNode {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status = child.asBase().tick()

    context(context: TreeContextBase)
    override suspend fun handleTransition() {
        child.asBase().transition()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTick() {
        child.asBase().handleBeforeTick()
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
        child.asBase().handleAfterTick()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
        child.asBase().handleBeforeTransition()
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
        child.asBase().handleAfterTransition()
    }
}

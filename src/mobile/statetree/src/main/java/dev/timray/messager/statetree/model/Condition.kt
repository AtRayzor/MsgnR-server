package dev.timray.messager.statetree.model

interface Condition : Node

internal class ConditionImpl(
    name: Any?,
    private val onTick: TreeContextBase.() -> BinaryStatus,
) : NodeBase(name = name),
    Condition {
    context(context: TreeContextBase)
    override fun handleBeforeTick() {
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
    }

    context(context: TreeContextBase)
    override suspend fun handleTick(): Status = with(context) { onTick().toStatus() }

    context(context: TreeContextBase)
    override suspend fun handleTransition() {
    }
}

package dev.timray.messager.statetree.model

import org.jetbrains.annotations.VisibleForTesting

internal sealed class SynchronousControlNode(
    name: Any?,
    children: List<Node>,
) : ControlNodeBase(name = name, children = children) {
    @VisibleForTesting
    protected var currentIndex: Int = 0

    context(context: TreeContextBase)
    override suspend fun handleTransition() {
        if (context.asInternal().transitionStatus != TransitionStatus.NONE) {
            currentIndex = 0
        }

        children
            .forEach { child -> child.asBase().transition() }
    }

    context(context: TreeContextBase)
    override fun handleBeforeTick() {
        children[currentIndex].asBase().handleBeforeTick()
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
        children[currentIndex].asBase().handleAfterTick()
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
        children[currentIndex].asBase().handleBeforeTransition()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
        children[currentIndex].asBase().handleAfterTransition()
    }
}

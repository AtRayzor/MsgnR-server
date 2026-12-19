package dev.timray.messager.statetree.model

interface Deriver<D : Any> : DecoratorNode

internal class DeriverImpl<S : Any, D : Any>(
    name: Any?,
    override val child: Node,
    val derive: (S) -> D,
    val update: (S, D) -> S,
) : DecoratorNodeBase(name),
    Deriver<D> {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        @Suppress("UNCHECKED_CAST")
        with(
            context.asInternal().derive(deriver = { state ->
                (state as? S)?.let { s -> derive(s) } ?: error("Invalid state type.")
            }, updater = { s, d ->
                update(s as S, d)
            }),
        ) {
            child.asBase().tick()
        }

    context(context: TreeContextBase)
    override suspend fun handleTransition() {
        super.handleTransition()
    }
}

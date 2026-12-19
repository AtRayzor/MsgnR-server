package dev.timray.messager.statetree.model

internal class RootState<S : Any>(
    name: Any?,
    child: Node,
    defaultExitStatus: BinaryStatus,
) : CompositeState(name = name, child = child, defaultExitStatus = defaultExitStatus) {
    context(context: CompositeStateTickContext<Any>)
    override suspend fun onTick(): Status = with(context.getTreeContext()) { child.asBase().tick() }
}

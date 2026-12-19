package dev.timray.messager.statetree.model

internal sealed class ReactiveControlNode(
    name: Any?,
    children: List<Node>,
) : SynchronousControlNode(name = name, children = children) {
    context(context: TreeContextBase)
    protected suspend fun haltAfter(index: Int) {
        val exitContext = context.asInternal().setEvent(MandatoryStopEvent)
        children.drop(index).forEach { child ->
            with(exitContext) { child.asBase().tick() }
        }
    }
}

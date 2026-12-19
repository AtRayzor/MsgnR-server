package dev.timray.messager.statetree.model

class Inverter(
    name: Any?,
    override val child: Node,
) : DecoratorNodeBase(name) {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        child.asBase().tick().let { returnedStatus ->
            when (returnedStatus) {
                Status.FAILURE -> Status.SUCCESS
                Status.RUNNING -> Status.RUNNING
                Status.SUCCESS -> Status.FAILURE
            }
        }
}

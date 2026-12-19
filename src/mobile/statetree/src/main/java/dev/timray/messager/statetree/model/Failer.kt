package dev.timray.messager.statetree.model

class Failer(
    name: Any?,
    override val child: Node,
) : DecoratorNodeBase(name) {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        child
            .asBase()
            .tick()
            .let { returnedStatus ->
                when (returnedStatus) {
                    Status.RUNNING -> Status.RUNNING
                    else -> Status.FAILURE
                }
            }
}

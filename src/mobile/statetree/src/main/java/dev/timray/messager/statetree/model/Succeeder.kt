package dev.timray.messager.statetree.model

class Succeeder internal constructor(
    name: Any?,
    override val child: Node,
    private val allowFail: (TreeContextBase.() -> Boolean)? = null,
) : DecoratorNodeBase(name) {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        (child as NodeBase).tick().let { returnedStatus ->
            if (returnedStatus == Status.FAILURE) {
                return@let if (allowFail != null && with(context) { allowFail() }) {
                    Status.FAILURE
                } else {
                    child.cachedStatus = Status.SUCCESS
                    Status.SUCCESS
                }
            }

            returnedStatus
        }
}

package dev.timray.messager.statetree.model

internal sealed class FilterBase(
    name: Any?,
    override val child: Node,
    private val leadingFilter: ((TreeContextBase) -> Boolean)? = null,
    private val trailingFilter: ((Status, TreeContextBase) -> Boolean)? = null,
) : DecoratorNodeBase(name) {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status {
        if (leadingFilter != null && !leadingFilter(context)) {
            return Status.FAILURE
        }

        return child
            .asBase()
            .tick()
            .let { returnedStatus ->
                trailingFilter ?: return@let returnedStatus
                when {
                    !trailingFilter(returnedStatus, context) -> Status.FAILURE
                    else -> returnedStatus
                }
            }
    }
}

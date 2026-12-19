package dev.timray.messager.statetree.model

import kotlinx.coroutines.awaitAll

sealed interface ParallelAll : ParallelControlNode

internal class InternalParallelAll(
    name: Any?,
    children: List<Node>,
) : ParallelControlNodeBase(name = name, children = children),
    ParallelAll {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        getDeferredStatuses()
            .awaitAll()
            .fold(StatusCounts()) { counts, status ->
                when (status) {
                    Status.FAILURE -> counts.copy(failureCount = counts.failureCount + 1)
                    Status.RUNNING -> counts.copy(runningCount = counts.runningCount + 1)
                    Status.SUCCESS -> counts.copy(successCount = counts.successCount + 1)
                }
            }.let { counts ->
                when (counts.runningCount) {
                    0 if counts.failureCount > 0 -> Status.FAILURE
                    0 -> Status.SUCCESS
                    else -> Status.RUNNING
                }
            }
}

package dev.timray.messager.statetree.model

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

sealed interface ParallelControlNode : ControlNode

sealed class ParallelControlNodeBase(
    name: Any?,
    children: List<Node>,
) : ControlNodeBase(name = name, children = children),
    ParallelControlNode {
    protected val childContexts = mutableMapOf<Any, TreeContextBase>()

    context(context: TreeContextBase)
    protected fun getDeferredStatuses(): List<Deferred<Status>> {
        if (children.isEmpty()) {
            error("Parallel control nodes are required to have one or more children.")
        }

        if (childContexts.isEmpty()) {
            val contextClones = context.asInternal().forkContext(children.size)
            childContexts.putAll(children.zip(contextClones).associate { (child, ctx) -> child.id to ctx })
        }

        return children
            .map { child ->
                childContexts[child.id]!!.let { ctx ->
                    ctx.asInternal().coroutineScope.async {
                        with(ctx) { child.asBase().tick() }
                    }
                }
            }.toList()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTick() {
        context
            .asInternal()
            .coroutineScope
            .launch {
                children.forEach { child ->
                    launch {
                        child.asBase().handleBeforeTick()
                    }
                }
            }
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
        context
            .asInternal()
            .coroutineScope
            .launch {
                children.forEach { child ->
                    launch {
                        child.asBase().handleAfterTick()
                    }
                }
            }
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
        context
            .asInternal()
            .coroutineScope
            .launch {
                children.forEach { child ->
                    launch {
                        child.asBase().handleBeforeTransition()
                    }
                }
            }
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
        context
            .asInternal()
            .coroutineScope
            .launch {
                children.forEach { child ->
                    launch {
                        child.asBase().handleAfterTransition()
                    }
                }
            }
    }

    context(context: TreeContextBase)
    override suspend fun handleTransition() {
        val jobs =
            children.map { child ->
                childContexts[child.id]!!.let { ctx ->
                    ctx
                        .asInternal()
                        .coroutineScope
                        .launch {
                            with(ctx.asInternal().setTransitionStatus(context.asInternal().transitionStatus)) {
                                child.asBase().transition()
                            }
                        }
                }
            }

        context
            .asInternal()
            .coroutineScope
            .launch {
                joinAll(*jobs.toTypedArray())
            }.join()
    }

    protected data class StatusCounts(
        val successCount: Int = 0,
        val failureCount: Int = 0,
        val runningCount: Int = 0,
    )
}

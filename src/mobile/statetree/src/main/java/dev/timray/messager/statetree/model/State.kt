package dev.timray.messager.statetree.model

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

sealed class State(
    name: Any?,
    internal val defaultCompletionStatus: BinaryStatus,
) : NodeBase(name = name) {
    protected var doActivityJob: Job? = null

    context(context: TreeContextBase)
    protected open fun onEnter() { }

    context(context: TreeContextBase)
    protected open fun onExit(): CompletionStatus = CompletionStatus.DEFAULT

    context(context: TreeContextBase)
    protected open fun doActivity(): Deferred<CompletionStatus> = context.asInternal().coroutineScope.async { CompletionStatus.DEFAULT }

    context(context: TreeContextBase)
    override fun handleBeforeTick() {
        onBeforeTick()
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
        onAfterTick()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
        onBeforeTransition()
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
        onAfterTransition()
    }

    context(context: TreeContextBase)
    internal open fun onBeforeTick() { }

    context(context: TreeContextBase)
    internal open fun onAfterTick() { }

    context(context: TreeContextBase)
    internal open fun onBeforeTransition() { }

    context(context: TreeContextBase)
    internal open fun onAfterTransition() { }

    context(context: TreeContextBase)
    protected fun createDoActivityJob(): Job {
        val internalContext = context.asInternal()

        return doActivity().also { job ->
            job.invokeOnCompletion { exc ->
                if (exc is CancellationException) {
                    return@invokeOnCompletion
                }

                internalContext.coroutineScope.launch {
                    val status = job.await()
                    internalContext.eventDispatcher.invoke(CompletionEvent(status))
                }
            }
        }
    }

    context(context: TreeContextBase)
    internal fun resolveTransitionStatus() =
        context.asInternal().transitionStatus.let { parentTransitionStatus ->
            when (parentTransitionStatus) {
                TransitionStatus.EXITING -> TransitionStatus.EXITING
                else -> transitionStatus
            }
        }
}

sealed class LeafStateBase(
    name: Any?,
    defaultExitStatus: BinaryStatus,
) : State(name = name, defaultExitStatus) {
    context(context: TreeContextBase)
    final override suspend fun handleTransition() {
        val internalContext = context.asInternal()

        when (resolveTransitionStatus()) {
            TransitionStatus.ENTERING -> {
                onEnter()
                doActivityJob = createDoActivityJob()
            }

            TransitionStatus.EXITING -> {
                doActivityJob?.also { job -> job.cancel() }
                onExit()
                    .also { completionStatus ->
                        internalContext.coroutineScope.launch {
                            internalContext.eventDispatcher(CompletionEvent(completionStatus))
                        }
                    }
            }

            TransitionStatus.NONE -> {
            }
        }
    }
}

abstract class LeafState(
    name: Any?,
    defaultExitStatus: BinaryStatus,
) : LeafStateBase(name = name, defaultExitStatus = defaultExitStatus) {
    context(context: TreeContextBase)
    override suspend fun handleTick(): Status =
        when (val event = context.event) {
            MandatoryStopEvent -> Status.FAILURE
            is CompletionEvent -> event.status.toStatus()
            else -> onTick()
        }

    context(context: TreeContextBase)
    protected abstract fun onTick(): Status
}

sealed interface CompositeStateTickContext<out S : Any> : TreeContext<S> {
    val childStatus: Status
}

internal sealed interface InternalCompositeStateTickContext<out S : Any> :
    CompositeStateTickContext<S>,
    InternalGenericTreeContext<S>

@Suppress("UNCHECKED_CAST")
internal data class CompositeStateTickContextImpl<S : Any>(
    val treeContext: CoreTreeContext,
    override val childStatus: Status,
) : InternalCompositeStateTickContext<S>,
    InternalGenericTreeContext<S> by (treeContext as InternalGenericTreeContext<S>)

abstract class CompositeStateBase(
    name: Any?,
    val child: Node,
    defaultExitStatus: BinaryStatus,
) : State(name = name, defaultCompletionStatus = defaultExitStatus) {
    context(context: TreeContextBase)
    final override suspend fun handleTick(): Status {
        val event = context.event

        if (event is CompletionEvent) {
            return event.status.toStatus()
        }

        val childStatus = (child as NodeBase).tick()

        if (childStatus == Status.FAILURE) {
            return Status.FAILURE
        }

        val updatedStatus =
            with(
                CompositeStateTickContextImpl<Any>(
                    treeContext = context.getCoreContext(),
                    childStatus = childStatus,
                ) as CompositeStateTickContext<Any>,
            ) {
                onTick()
            }

        if (updatedStatus != Status.RUNNING) {
            with(context.asInternal().setEvent(MandatoryStopEvent)) { child.tick() }
        }

        return updatedStatus
    }

    context(context: TreeContextBase)
    final override suspend fun handleTransition() {
        val internalContext = context.asInternal()
        when (resolveTransitionStatus()) {
            TransitionStatus.ENTERING -> {
                onEnter()
                child.asBase().transition()
                doActivityJob = createDoActivityJob()
            }

            TransitionStatus.EXITING -> {
                child.asBase().transition()
                doActivityJob?.also { job -> job.cancel() }
                onExit()
                    .also { completionStatus ->
                        internalContext.coroutineScope.launch {
                            internalContext.eventDispatcher(CompletionEvent(completionStatus))
                        }
                    }
            }

            TransitionStatus.NONE -> {
                child.asBase().transition()
            }
        }
    }

    context(context: CompositeStateTickContext<Any>)
    abstract suspend fun onTick(): Status

    context(context: TreeContextBase)
    override fun handleBeforeTick() {
        child.asBase().handleBeforeTick()
        super.handleBeforeTick()
    }

    context(context: TreeContextBase)
    override fun handleAfterTick() {
        super.handleAfterTick()
        child.asBase().handleAfterTick()
    }

    context(context: TreeContextBase)
    override fun handleBeforeTransition() {
        child.asBase().handleBeforeTransition()
        super.handleBeforeTransition()
    }

    context(context: TreeContextBase)
    override fun handleAfterTransition() {
        super.handleAfterTransition()
        child.asBase().handleAfterTransition()
    }
}

abstract class CompositeState(
    name: Any?,
    child: Node,
    defaultExitStatus: BinaryStatus,
) : CompositeStateBase(name = name, child = child, defaultExitStatus = defaultExitStatus)

internal fun <S : Any> CompositeStateTickContext<S>.getTreeContext() =
    (this as CompositeStateTickContextImpl<S>).treeContext as InternalTreeContext

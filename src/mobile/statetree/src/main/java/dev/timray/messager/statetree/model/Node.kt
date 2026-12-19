package dev.timray.messager.statetree.model

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.annotations.VisibleForTesting

sealed interface Node {
    val id: Any
    val name: Any?
    val status: Status?
}

sealed interface DecoratorOrControlNode : Node

sealed class NodeBase(
    override val id: Any = generateNodeId(),
    override val name: Any?,
) : Node {
    final override var status: Status? = null
        @VisibleForTesting
        internal set

    internal var cachedStatus: Status? = null

    internal var transitionStatus: TransitionStatus = TransitionStatus.NONE
        @VisibleForTesting
        set

    context(context: TreeContextBase)
    internal abstract fun handleBeforeTick()

    context(context: TreeContextBase)
    internal abstract fun handleAfterTick()

    context(context: TreeContextBase)
    internal abstract fun handleBeforeTransition()

    context(context: TreeContextBase)
    internal abstract fun handleAfterTransition()

    context(context: TreeContextBase)
    suspend fun tick(): Status =
        coroutineScope {
            async {
                try {
                    handleBeforeTick()
                    tryCapturePreTickTrace()

                    handleTick()
                        .let { status -> interceptStatus(status) }
                        .also { updatedStatus ->

                            if (context.event == MandatoryStopEvent) {
                                cachedStatus = Status.FAILURE
                                return@async Status.FAILURE
                            }

                            beforeStatusUpdated(status, updatedStatus)
                            cachedStatus = cachedStatus ?: updatedStatus

                            transitionStatus =
                                when {
                                    cachedStatus == status -> {
                                        TransitionStatus.NONE
                                    }

                                    cachedStatus == Status.RUNNING -> {
                                        TransitionStatus.ENTERING
                                    }

                                    status == Status.RUNNING -> {
                                        TransitionStatus.EXITING
                                    }

                                    else -> {
                                        TransitionStatus.NONE
                                    }
                                }
                            afterStatusSet(cachedStatus, updatedStatus)
                            handleAfterTick()
                        }
                } catch (exc: Throwable) {
                    throw exc
                } finally {
                    tryCapturePostTickTrace()
                }
            }
        }.await()

    context(context: TreeContextBase)
    internal suspend fun transition() =
        context
            .asInternal()
            .coroutineScope
            .launch {
                tryCapturePreExecutionTrace()

                try {
                    val updatedStatus = cachedStatus
                    val resolvedTransitionStatus =
                        transitionStatus.let { currentTransitionStatus ->
                            when (val parentStatus = context.asInternal().transitionStatus) {
                                TransitionStatus.EXITING -> TransitionStatus.EXITING
                                else -> currentTransitionStatus
                            }
                        }

                    if (updatedStatus == null) {
                        handleTransition()

                        return@launch
                    }

                    status = updatedStatus
                    handleBeforeTransition()

                    when (resolvedTransitionStatus) {
                        TransitionStatus.ENTERING -> {
                            with(context.asInternal().markAsEntering()) {
                                handleTransition()
                            }
                        }

                        TransitionStatus.EXITING -> {
                            with(context.asInternal().markAsExiting()) {
                                handleTransition()
                            }
                        }

                        TransitionStatus.NONE -> {
                            with(context.asInternal().resetIsExecuting()) {
                                handleTransition()
                            }
                        }
                    }
                    handleAfterTransition()
                } catch (exc: Throwable) {
                    throw exc
                } finally {
                    transitionStatus = TransitionStatus.NONE
                    cachedStatus = null
                    tryCapturePostExecutionTrace()
                }
            }.join()

    context(context: TreeContextBase)
    protected abstract suspend fun handleTick(): Status

    context(context: TreeContextBase)
    protected abstract suspend fun handleTransition()

    context(context: TreeContextBase)
    protected open suspend fun interceptStatus(status: Status) = status

    context(context: TreeContextBase)
    protected open suspend fun beforeStatusUpdated(
        currentStatus: Status?,
        newStatus: Status,
    ) { }

    context(context: TreeContextBase)
    protected open suspend fun afterStatusSet(
        previousStatus: Status?,
        status: Status,
    ) { }

    context(context: TreeContextBase)
    private fun tryCapturePreTickTrace() {
        @Suppress("UNCHECKED_CAST")
        (context as? NodeTickTraceContext<*, NodeBase>)
            ?.captureBeforeTickTrace
            ?.also { capture -> capture() }
    }

    context(context: TreeContextBase)
    private fun tryCapturePostTickTrace() {
        @Suppress("UNCHECKED_CAST")
        (context as? NodeTickTraceContext<*, NodeBase>)
            ?.captureAfterTickTrace
            ?.also { capture -> capture() }
    }

    context(context: TreeContextBase)
    private fun tryCapturePreExecutionTrace() {
        @Suppress("UNCHECKED_CAST")
        (context as? NodeTickTraceContext<*, NodeBase>)
            ?.captureBeforeExecutionTrace
            ?.also { capture -> capture() }
    }

    context(context: TreeContextBase)
    private fun tryCapturePostExecutionTrace() {
        @Suppress("UNCHECKED_CAST")
        (context as? NodeTickTraceContext<*, NodeBase>)
            ?.captureAfterExecutionTrace
            ?.also { capture -> capture() }
    }
}

internal fun Node.asBase() = this as NodeBase

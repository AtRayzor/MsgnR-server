package dev.timray.messager.statetree.model

import dev.timray.messager.statetree.newCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.sequences.Sequence

sealed interface TreeContextBase {
    val state: Any
    val event: Event?
}

internal sealed interface InternalTreeContext : TreeContextBase {
    val coroutineScope: CoroutineScope
    val transitionStatus: TransitionStatus

    val eventFlow: Flow<Event>
    val eventDispatcher: suspend (Event) -> Unit

    val parameters: Sequence<Any?>

    val services: Map<Any, () -> Any>

    val emitStateCallback: suspend () -> Unit
}

sealed interface TreeContext<out S> : TreeContextBase
    where S : Any {
    override val state: S
    override val event: Event?
}

internal sealed interface CoreTreeContext : InternalTreeContext

internal sealed interface InternalGenericTreeContext<out S> :
    TreeContext<S>,
    InternalTreeContext
    where S : Any

internal sealed interface GenericCoreTreeContext<S : Any> :
    InternalGenericTreeContext<S>,
    CoreTreeContext

internal data class TreeContextImpl<S>(
    val stateFlow: MutableStateFlow<S>,
    override val event: Event? = null,
    override val coroutineScope: CoroutineScope,
    override val transitionStatus: TransitionStatus = TransitionStatus.NONE,
    override val eventDispatcher: suspend (Event) -> Unit = { },
    override val parameters: Sequence<Any?> = emptySequence(),
    override val services: Map<Any, () -> Any> = emptyMap(),
    override val eventFlow: Flow<Event> = emptyFlow(),
    override val emitStateCallback: suspend () -> Unit = { },
) : InternalGenericTreeContext<S>,
    CoreTreeContext
    where S : Any {
    override val state: S
        get() = stateFlow.value
}

internal fun TreeContextBase.asInternal() = this as InternalTreeContext

internal fun TreeContextBase.getCoreContext(): CoreTreeContext =
    when (this) {
        is CoreTreeContext -> {
            this
        }

        else -> {
            when (this) {
                is CompositeStateTickContextImpl<*> -> treeContext
            }
        }
    }

internal fun <C : InternalTreeContext, D : Any> C.derive(
    deriver: (Any) -> D,
    updater: (Any, D) -> Any,
) = when (this) {
    is NodeTickTraceContextImpl<*, *> -> {
        @Suppress("UNCHECKED_CAST")
        this as NodeTickTraceContextImpl<*, NodeBase>
        NodeTickTraceContextImpl<D, NodeBase>(
            coroutineScope = coroutineScope,
            transitionStatus = transitionStatus,
            state = deriver(state),
            event = event,
            captureBeforeTickTrace = captureBeforeTickTrace,
            captureAfterTickTrace = captureAfterTickTrace,
            captureBeforeExecutionTrace = captureBeforeExecutionTrace,
            captureAfterExecutionTrace = captureAfterExecutionTrace,
            eventDispatcher = eventDispatcher,
            parameters = parameters,
            services = services,
            eventFlow = eventFlow,
            emitStateCallback = emitStateCallback,
        )
    }

    is TreeContextImpl<*> -> {
        @Suppress("UNCHECKED_CAST")
        this as TreeContextImpl<Any>
        deriveTreeContextImpl(deriver, updater = updater)
    }

    is CompositeStateTickContextImpl<*> -> {
        CompositeStateTickContextImpl(
            treeContext = treeContext.deriverCore(deriver, updater),
            childStatus = childStatus,
        )
    }
}

private fun <D : Any> CoreTreeContext.deriverCore(
    deriver: (Any) -> D,
    updater: (Any, D) -> Any,
): CoreTreeContext =
    when (this) {
        is NodeTickTraceContextImpl<*, *> -> {
            NodeTickTraceContextImpl<D, NodeBase>(
                coroutineScope = coroutineScope,
                transitionStatus = transitionStatus,
                state = deriver(state),
                event = event,
                captureBeforeTickTrace = { },
                captureAfterTickTrace = {},
                captureBeforeExecutionTrace = {},
                captureAfterExecutionTrace = {},
                eventDispatcher = eventDispatcher,
                parameters = parameters,
                services = services,
                eventFlow = eventFlow,
                emitStateCallback = emitStateCallback,
            )
        }

        is TreeContextImpl<*> -> {
            @Suppress("UNCHECKED_CAST")
            this as TreeContextImpl<Any>
            deriveTreeContextImpl(deriver = { state -> deriver(state) }, updater = { s, d -> captureAndUpdate(s, d, updater) })
        }
    }

private fun <S : Any, D : Any> captureAndUpdate(
    current: S,
    derived: D,
    updater: (S, D) -> S,
): S = updater(current, derived)

private fun <S : Any, D : Any> TreeContextImpl<S>.deriveTreeContextImpl(
    deriver: (S) -> D,
    updater: (S, D) -> S,
): TreeContextImpl<D> =
    TreeContextImpl(
        stateFlow =
            MutableStateFlow(deriver(stateFlow.value))
                .also { flow ->
                    coroutineScope.launch {
                        stateFlow.map(deriver).collect(flow)
                    }
                }.also { flow ->
                    coroutineScope.launch {
                        flow.collect { state ->
                            stateFlow.update { current -> updater(current, state) }
                        }
                    }
                },
        event = event,
        coroutineScope = coroutineScope,
        transitionStatus = transitionStatus,
        eventDispatcher = eventDispatcher,
        parameters = parameters,
        services = services,
        eventFlow = eventFlow,
        emitStateCallback = emitStateCallback,
    )

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.setEvent(newEvent: Event): C =
    when (this) {
        is TreeContextImpl<*> -> copy(event = newEvent)
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.setEvent(newEvent))
        is NodeTickTraceContextImpl<*, *> -> copy(event = newEvent)
    } as C

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.clearEvent(): C =
    when (this) {
        is TreeContextImpl<*> -> copy(event = null)
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.clearEvent())
        is NodeTickTraceContextImpl<*, *> -> copy(event = null)
    } as C

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.setTransitionStatus(transitionStatus: TransitionStatus): C =
    when (this) {
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.setTransitionStatus(transitionStatus))
        is TreeContextImpl<*> -> copy(transitionStatus = transitionStatus)
        is NodeTickTraceContextImpl<*, *> -> copy(transitionStatus = transitionStatus)
    } as C

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.markAsEntering(): C =
    when (this) {
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.markAsEntering())
        is TreeContextImpl<*> -> copy(transitionStatus = TransitionStatus.ENTERING)
        is NodeTickTraceContextImpl<*, *> -> copy(transitionStatus = TransitionStatus.ENTERING)
    } as C

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.markAsExiting(): C =
    when (this) {
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.markAsExiting())
        is TreeContextImpl<*> -> copy(transitionStatus = TransitionStatus.EXITING)
        is NodeTickTraceContextImpl<*, *> -> copy(transitionStatus = TransitionStatus.EXITING)
    } as C

@Suppress("UNCHECKED_CAST")
internal fun <C : InternalTreeContext> C.resetIsExecuting(): C =
    when (this) {
        is CompositeStateTickContextImpl<*> -> copy(treeContext = treeContext.resetIsExecuting())
        is TreeContextImpl<*> -> copy(transitionStatus = TransitionStatus.NONE)
        is NodeTickTraceContextImpl<*, *> -> copy(transitionStatus = TransitionStatus.NONE)
    } as C

internal fun <C : InternalTreeContext> C.forkContext(
    count: Int,
    coroutineContext: CoroutineContext? = null,
): List<InternalTreeContext> =
    when (this) {
        is NodeTickTraceContextImpl<*, *> -> {
            List(count) {
                copy(state = state, coroutineScope = coroutineScope.newCoroutineScope(coroutineContext))
            }
        }

        is TreeContextImpl<*> -> {
            List(
                count,
            ) {
                copy(coroutineScope = coroutineScope.newCoroutineScope(coroutineContext))
            }
        }

        is CompositeStateTickContextImpl<*> -> {
            treeContext.forkContext(count)
        }
    }

internal fun <S : Any, C : InternalGenericTreeContext<S>> C.updateState(updater: (S) -> S): C =
    when (val context = this as InternalGenericTreeContext<S>) {
        is CompositeStateTickContextImpl<S> -> {
            context.copy(
                treeContext = (context.treeContext as InternalGenericTreeContext<S>).updateState(updater) as CoreTreeContext,
            )
        }

        is NodeTickTraceContextImpl<S, *> -> {
            context.copy(state = updater(state))
        }

        is TreeContextImpl<S> -> {
            context.stateFlow.update { s -> updater(s) }
            context
        }
    } as C

package dev.timray.messager.statetree.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.sequences.Sequence

internal data class ExecutionSnapshot(
    val status: Status,
    val cachedStatus: Status?,
)

internal data class TickSnapshot(
    val currentStatus: Status,
    val returnedStatus: Status?,
)

internal sealed interface NodeTestTraces {
    val tickCount: Int
    val executionCount: Int
    val executionSnapshots: List<ExecutionSnapshot>
    val tickSnapshots: List<TickSnapshot>
}

internal sealed interface MutableNodeTestTraces : NodeTestTraces {
    override var tickCount: Int

    override var executionCount: Int

    override val executionSnapshots: MutableList<ExecutionSnapshot>
    override val tickSnapshots: MutableList<TickSnapshot>
}

internal sealed interface NodeTickTraceContext<S : Any, in N : NodeBase> : InternalGenericTreeContext<S> {
    val captureBeforeTickTrace: (N.() -> Unit)?
    val captureAfterTickTrace: (N.() -> Unit)?
    val captureBeforeExecutionTrace: (N.() -> Unit)?
    val captureAfterExecutionTrace: (N.() -> Unit)?
}

internal data class NodeTickTraceContextImpl<S : Any, in N : NodeBase>(
    override val coroutineScope: CoroutineScope,
    override val transitionStatus: TransitionStatus = TransitionStatus.NONE,
    override val state: S,
    override val event: Event? = null,
    override val captureBeforeTickTrace: (N.() -> Unit)? = null,
    override val captureAfterTickTrace: (N.() -> Unit)? = null,
    override val captureBeforeExecutionTrace: (N.() -> Unit)? = null,
    override val captureAfterExecutionTrace: (N.() -> Unit)? = null,
    override val eventDispatcher: suspend (Event) -> Unit = { },
    override val parameters: Sequence<Any?> = emptySequence(),
    override val services: Map<Any, () -> Any> = emptyMap(),
    override val eventFlow: Flow<Event> = emptyFlow(),
    override val emitStateCallback: suspend () -> Unit = { },
) : NodeTickTraceContext<S, N>,
    CoreTreeContext

internal fun NodeTestTraces.asMutable() = this as MutableNodeTestTraces

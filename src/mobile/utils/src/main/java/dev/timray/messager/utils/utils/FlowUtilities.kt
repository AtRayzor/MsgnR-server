package dev.timray.messager.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun <T> Flow<T>.mutableStateFlowIn(
    coroutineScope: CoroutineScope,
    initialValue: T,
): MutableStateFlow<T> {
    val mutableStateFlow = MutableStateFlow(initialValue)

    coroutineScope.launch {
        collect(mutableStateFlow)
    }

    return mutableStateFlow
}

fun <T> Flow<T>.divergentStateIn(
    coroutineScope: CoroutineScope,
    initialValue: T,
): MutableStateFlow<T> {
    val mutableStateFlow = MutableStateFlow(initialValue)
    val upstreamJob =
        coroutineScope.launch {
            collect(mutableStateFlow)
        }

    return DivergentStateFlow(
        innerStateFlow = mutableStateFlow,
        upstreamJob = upstreamJob,
    )
}

@OptIn(ExperimentalForInheritanceCoroutinesApi::class)
class DivergentStateFlow<T>(
    private val innerStateFlow: MutableStateFlow<T>,
    private var upstreamJob: Job? = null,
) : MutableStateFlow<T> {
    override var value: T
        get() = innerStateFlow.value
        set(value) {
            update { value }
        }

    override fun compareAndSet(
        expect: T,
        update: T,
    ): Boolean =
        innerStateFlow
            .compareAndSet(expect, update)
            .also { success ->
                if (success) {
                    upstreamJob?.cancel()
                }
            }

    override val replayCache: List<T>
        get() = innerStateFlow.replayCache

    override suspend fun collect(collector: FlowCollector<T>): Nothing =
        innerStateFlow.collect(collector)

    override val subscriptionCount: StateFlow<Int>
        get() = TODO("Not yet implemented")

    override suspend fun emit(value: T) {
        upstreamJob?.cancel()
        innerStateFlow.emit(value)
    }

    override fun tryEmit(value: T): Boolean =
        tryEmit(value)
            .also { emitted ->
                if (emitted) {
                    upstreamJob?.cancel()
                }
            }

    @ExperimentalCoroutinesApi
    override fun resetReplayCache() {
        innerStateFlow.resetReplayCache()
    }
}

suspend fun <T, U> combineCollect(
    flow1: Flow<T>,
    flow2: Flow<U>,
    collector: (T, U) -> Unit,
) = combineTransform<T, U, CollectedPair<T, U>>(flow1, flow2) { left, right ->
    emit(CollectedPair(left, right))
}.collect { pair ->
    collector(pair.left, pair.right)
}

private data class CollectedPair<T, U>(
    val left: T,
    val right: U,
)

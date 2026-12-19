package dev.timray.messager.statetree.execution

import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.InternalEvent
import dev.timray.messager.statetree.model.NodeBase
import dev.timray.messager.statetree.model.RootNode
import dev.timray.messager.statetree.model.StateChangedEvent
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.model.TerminateTreeEvent
import dev.timray.messager.statetree.model.TreeContextBase
import dev.timray.messager.statetree.model.TreeContextImpl
import dev.timray.messager.statetree.model.asInternal
import dev.timray.messager.statetree.newCoroutineScope
import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.annotations.VisibleForTesting
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.milliseconds

internal data class TreeRunnerTestTraces(
    @Volatile var tickCount: Int = 0,
    val inputEventTraceCallback: (suspend (Event) -> Unit)? = null,
    val executedEventTraceCallback: (suspend (Event) -> Unit)? = null,
)

internal class TreeRunner(
    initial: Any,
    scope: CoroutineScope,
    private val root: RootNode,
    private val testTraces: TreeRunnerTestTraces? = null,
) {
    val state: StateFlow<Any>
        field = MutableStateFlow(initial)
    private var job: Job? = null

    @Volatile
    private var _startUpJob: CompletableJob? = null

    internal val startUpJob: Job?
        get() = _startUpJob
    private val eventQueue = EventQueue()
    private val inputBuffer = Channel<Event>(Channel.UNLIMITED)
    private val executionBuffer = Channel<Event>(Channel.UNLIMITED)

    internal val eventFlow: Flow<Event>
        field = MutableSharedFlow<Event>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val emitStateSignal = Channel<EmitStateSignal>(capacity = Channel.UNLIMITED)

    fun <S : Any> getEmittedStateFlow(klass: KClass<S>): Flow<S> =
        eventFlow
            .filterIsInstance(klass)
            .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .shareIn(
                context.asInternal().coroutineScope,
                started = SharingStarted.Lazily,
                replay = 1,
            )

    @Volatile
    private var context =
        TreeContextImpl<Any>(stateFlow = state, coroutineScope = scope.newCoroutineScope(), eventFlow = eventFlow, emitStateCallback = {
        })

    suspend fun isRunning(): Boolean {
        startUpJob?.join()
        delay(5.milliseconds)

        return root.status == Status.RUNNING
    }

    fun start() {
        _startUpJob = Job()
        if (job != null) {
            return
        }

        job = launchRunner()
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    fun call(event: Event) {
        inputBuffer.trySend(event)
    }

    suspend fun send(event: Event) {
        inputBuffer.send(event)
    }

    private fun launchRunner() =
        context.coroutineScope.launch {
            run(root as NodeBase, context)
            launch { startListeners() }
            _startUpJob?.complete()
        }

    private suspend fun startListeners() =
        supervisorScope {
            launch {
                for (event in inputBuffer) {
                    ensureActive()

                    if (testTraces?.inputEventTraceCallback != null) {
                        testTraces.inputEventTraceCallback(event)
                    }

                    updateEventQueue(event)
                }
            }

            launch {
                for (event in executionBuffer) {
                    ensureActive()

                    if (testTraces?.executedEventTraceCallback != null) {
                        testTraces.executedEventTraceCallback(event)
                    }

                    val initialContext = context.copy(event = event)
                    run(root as NodeBase, initialContext)
                    eventFlow.emit(event)
                }
            }

            launch {
                context.stateFlow.collect {
                    updateEventQueue(StateChangedEvent)
                }
            }
        }

    private suspend fun dispatchEvent(event: Event) {
        if (event is InternalEvent) {
            return
        }

        eventFlow.emit(event)
    }

    private suspend fun updateEventQueue(event: Event) {
        if (!eventQueue.tryUnique(event)) {
            return
        }

        executionBuffer.send(eventQueue.dequeue())
    }

    private suspend fun run(
        node: NodeBase,
        context: TreeContextBase,
    ) = with(context) {
        testTraces?.tickCount++
        node.tick()
        node.transition()
        tryCompleteTestSyncJob()
    }

    @VisibleForTesting
    internal var testSyncJob: CompletableJob? = null

    private fun tryCompleteTestSyncJob() {
        testSyncJob?.complete()
        testSyncJob = null
    }
}

private class EventQueue {
    private val lock = Mutex()

    @Volatile
    private var innerList = emptyList<Event>()

    fun isEmpty() = innerList.isEmpty()

    fun peek(): Event? = innerList.firstOrNull()

    fun hasMatching(event: Event) = innerList.contains(event)

    suspend fun tryUnique(event: Event): Boolean {
        if (hasMatching(event)) {
            return false
        }

        enqueue(event)

        return true
    }

    suspend fun enqueue(event: Event) =
        lock.withLock {
            when (event) {
                is TerminateTreeEvent -> {
                    innerList = listOf(event)
                }

                is InternalEvent -> {
                    val firstNonInnerIndex =
                        innerList.indexOfFirst { enqueuedEvent ->
                            enqueuedEvent !is InternalEvent
                        }

                    when (firstNonInnerIndex) {
                        -1, 0 -> {
                            innerList = listOf(event) + innerList
                        }

                        else -> {
                            innerList.take(firstNonInnerIndex) + event +
                                innerList.drop(firstNonInnerIndex)
                        }
                    }
                }

                else -> {
                    innerList = innerList + event
                }
            }
        }

    suspend fun dequeue(): Event =
        lock.withLock {
            val first = innerList.first()
            innerList = innerList.drop(1)
            first
        }

    suspend fun clear() =
        lock.withLock {
            innerList = emptyList()
        }
}

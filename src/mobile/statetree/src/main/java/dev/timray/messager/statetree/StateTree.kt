package dev.timray.messager.statetree

import co.touchlab.kermit.Logger
import dev.timray.messager.statetree.execution.TreeRunner
import dev.timray.messager.statetree.model.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.jetbrains.annotations.VisibleForTesting

sealed interface StateTree<S : Any> {
    val stateFlow: Flow<S>

    val state: S

    fun start()

    fun stop()

    suspend fun send(event: Event)

    fun call(event: Event)

    fun addEventFlow(eventFlow: Flow<Event>)

    fun onEvent(block: (Event) -> Unit)

    fun onStateChange(block: (S) -> Unit)
}

internal class DefaultStateTree<S : Any>(
    private val parentScope: CoroutineScope,
    private val runner: TreeRunner,
) : StateTree<S> {
    private val log = Logger.withTag("StateTree")
    private lateinit var treeScope: CoroutineScope

    private var onEventHandler: ((Event) -> Unit)? = null

    @Suppress("UNCHECKED_CAST")
    override val stateFlow: Flow<S>
        get() = runner.state as Flow<S>

    @Suppress("UNCHECKED_CAST")
    override val state: S
        get() = runner.state.value as S

    override fun start() {
        treeScope = parentScope.newCoroutineScope()
        runner.start()
    }

    override fun stop() {
        runner.stop()
        treeScope.cancel()
    }

    override suspend fun send(event: Event) {
        onEventHandler?.invoke(event)

        ensureRunning {
            runner.send(event)
        }
    }

    override fun call(event: Event) {
        onEventHandler?.invoke(event)

        treeScope.launch {
            ensureRunning {
                runner.call(event)
            }
        }
    }

    override fun addEventFlow(eventFlow: Flow<Event>) {
        treeScope.launch {
            log.d("Starting event collection.")
            eventFlow
                .distinctUntilChanged()
                .buffer(capacity = 128, onBufferOverflow = BufferOverflow.SUSPEND)
                .collect { event ->
                    log.d("Received event of type '${event::class.simpleName}'")
                    runCatching { send(event) }
                }
        }
    }

    override fun onEvent(block: (Event) -> Unit) {
        onEventHandler = block
    }

    override fun onStateChange(block: (S) -> Unit) {
        treeScope.launch {
            runner.state.collect { state ->
                @Suppress("UNCHECKED_CAST")
                block(state as S)
            }
        }
    }

    private suspend inline fun <R> ensureRunning(block: () -> R): R {
        if (!runner.isRunning()) {
            error("The state tree is not currently running.  Please call start first.")
        }

        return block()
    }

    @VisibleForTesting
    fun getTestSyncJobInternal(): Job =
        Job()
            .also { job -> runner.testSyncJob = job }
}

@VisibleForTesting
internal fun <S : Any> StateTree<S>.asDefault() = this as DefaultStateTree<S>

@VisibleForTesting
fun <S : Any> StateTree<S>.getTestSyncJob() = asDefault().getTestSyncJobInternal()

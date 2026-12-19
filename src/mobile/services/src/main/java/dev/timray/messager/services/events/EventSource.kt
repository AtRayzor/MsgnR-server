package dev.timray.messager.services.events

import android.util.Log
import dev.timray.messager.utils.utils.ProducerLock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface EventSource<T> {
    fun subscribe(id: Any): Flow<T>

    fun unsubscribe(id: Any)

    context(receiver: Any)
    fun subscribeByContext(): Flow<T>

    context(receiver: Any)
    fun unsubscribeByContext()
}

interface EventPublisher<T> {
    fun publish(event: T): Job
}

private data class Subscription<T>(
    val buffer: Channel<T> = Channel<T>(capacity = Channel.UNLIMITED),
    val lock: ProducerLock = ProducerLock(),
)

internal abstract class EventBus<T>(
    private val coroutineScope: CoroutineScope,
) : EventSource<T>,
    EventPublisher<T> {
    private val lock = Any()
    private val mutex = Mutex()
    private val subscriptions = mutableMapOf<Any, Subscription<T>>()

    override fun subscribe(id: Any): Flow<T> =
        synchronized(lock) {
            Log.d(
                "EventBus-Subscribe",
                "Creating subscription for '$id' in '${this@EventBus::class.simpleName}'.",
            )
            subscriptions
                .getOrPut(id) {
                    Subscription<T>(lock = ProducerLock.create(coroutineScope))
                        .apply { lock.lock() }
                }.let { sub ->
                    sub.buffer
                        .consumeAsFlow()
                        .onStart { sub.lock.release() }
                        .shareIn(
                            scope = coroutineScope,
                            started = SharingStarted.Lazily,
                            replay = 1,
                        )
                }
        }

    override fun unsubscribe(id: Any) {
        synchronized(lock) {
            subscriptions.remove(id)
        }
    }

    context(receiver: Any)
    override fun subscribeByContext() = subscribe(receiver::class)

    context(receiver: Any)
    override fun unsubscribeByContext() = unsubscribe(receiver::class)

    override fun publish(event: T): Job =
        coroutineScope.launch {
            publishCore(event)
        }

    private suspend fun publishCore(event: T) =
        supervisorScope {
            launch {
                mutex.withLock {
                    Log.d(
                        "EventBus-Publish",
                        "Publishing event '$event' from ${this@EventBus::class.simpleName}.",
                    )
                    subscriptions.values
                        .map { sub ->
                            launch {
                                sub.lock.wait()
                                sub.buffer.send(event)
                            }
                        }.joinAll()
                }
            }
        }
}

suspend fun <T> EventSource<T>.consume(
    id: Any,
    block: suspend (T) -> Unit,
) = supervisorScope {
    try {
        subscribe(id).collect { item ->
            runCatching { block(item) }
        }
    } finally {
        unsubscribe(id)
    }
}

@JvmName("consumeByContext")
context(receiver: Any)
suspend fun <T> EventSource<T>.consume(block: suspend (T) -> Unit) = consume(receiver::class, block)

private fun <T> Channel<T>.safeInvokeOnClose(handler: (Throwable?) -> Unit) =
    try {
        invokeOnClose(handler)
    } catch (tr: Throwable) {
        // Suppress exception.
    }

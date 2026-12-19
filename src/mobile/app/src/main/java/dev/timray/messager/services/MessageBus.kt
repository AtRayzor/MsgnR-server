package dev.timray.messager.services

import dev.timray.messager.utils.utils.ProducerLock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.reflect.KClass

interface MessageSource<T : Any> {
    fun subscribe(
        id: Any,
        messageType: KClass<out T>,
    ): Flow<T>

    fun unsubscribe(id: Any)
}

interface MessagePublisher<T : Any> {
    suspend fun publish(message: T): Job
}

inline fun <reified M : Any> MessageSource<Any>.subscribe(id: Any): Flow<M> =
    subscribe(id, M::class)
        .filterIsInstance()

data class MessageSubscription<T : Any>(
    val buffer: Channel<T> = Channel(capacity = Channel.UNLIMITED),
    val lock: ProducerLock = ProducerLock(),
    val messageType: KClass<out T>,
)

abstract class MessageBus<M : Any>(
    private val coroutineScope: CoroutineScope,
) : MessageSource<M>,
    MessagePublisher<M> {
    private val lock = Any()
    private val mutex = Mutex()
    private val subscriptions = mutableMapOf<Any, MessageSubscription<M>>()

    override fun subscribe(
        id: Any,
        messageType: KClass<out M>,
    ): Flow<M> =
        synchronized(lock) {
            subscriptions
                .getOrPut(id) {
                    MessageSubscription(
                        lock = ProducerLock.create(coroutineScope),
                        messageType = messageType,
                    ).apply { lock.lock() }
                }.let { sub ->
                    sub.buffer
                        .consumeAsFlow()
                        .onStart { sub.lock.release() }
                }
        }

    override fun unsubscribe(id: Any) {
        synchronized(lock) {
            subscriptions.remove(id)
        }
    }

    override suspend fun publish(message: M): Job =
        coroutineScope.launch {
            publishCore(message, message::class)
        }

    private suspend fun publishCore(
        message: M,
        messageKlass: KClass<out M>,
    ) = supervisorScope {
        mutex.withLock {
            subscriptions
                .filterValues { sub -> sub.messageType == messageKlass }
                .values
                .map { sub ->
                    launch {
                        sub.lock.wait()
                        sub.buffer.send(message)
                    }
                }
        }
    }
}

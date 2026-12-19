package dev.timray.messager.services.events

import android.util.Log
import dev.timray.messager.di.AppCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Inject
@SingleIn(AppScope::class)
class EventBroker(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
) {
    // private val eventDispatcher = Executors.newFixedThreadPool(4).asCoroutineDispatcher()
    private val subscriptionLock = Any()

    private val subscribers = ConcurrentHashMap<Uuid, BrokerSubscription<*>>()
    private val publicationBuffer = Channel<BrokerMessage<*>>(capacity = Channel.UNLIMITED)

    private val messageCache = ConcurrentHashMap<KClass<*>, Any>()

    private val publishLock = Mutex()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun clear() {
    }

    private data class BrokerMessage<M : Any>(
        val klass: KClass<M>,
        val payload: M,
    )

    private fun <T : Any> Channel<T>.sendFromMessageCache(messageKlass: KClass<T>) {
        messageCache
            .filterKeys { klass -> messageKlass.isSubclassOf(klass) }
            .values
            .filterIsInstance(messageKlass.java)
            .forEach { message -> trySend(message) }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun <T : Any> subscribe(messageKlass: KClass<T>): Flow<T> =
        synchronized(subscriptionLock) {
            val subscription =
                BrokerSubscription(messageKlass)
                    .also { sub -> sub.buffer.sendFromMessageCache(messageKlass) }
            val key = Uuid.generateV7()

            subscription
                .buffer
                .receiveAsFlow()
                .onStart {
                    addSubscriber(key, subscription)
                }.onCompletion { tr ->
                    coroutineScope {
                        if (tr !is CancellationException) {
                            Log.d(
                                "EventBroker-emit",
                                "An exception occurred while trying to " +
                                    "emit event an .",
                            )
                            return@coroutineScope
                        }
                        subscribers.remove(key)
                        ensureActive()
                    }
                }.distinctUntilChanged()
                .onEach { message ->
                    Log.d("EventBroker-emit", "Emitting event of type '${message::class}'.")
                }.catch { tr ->
                    coroutineScope {
                        if (tr is CancellationException) {
                            ensureActive()
                        }

                        Log.d(
                            "EventBroker-emit",
                            "An exception occurred while trying to " +
                                "emit event an .",
                        )
                    }
                }
        }

    private fun addSubscriber(
        key: Uuid,
        subscription: BrokerSubscription<*>,
    ) {
        val wasEmpty = subscribers.isNotEmpty()
        subscribers[key] = subscription

        if (wasEmpty && subscribers.isNotEmpty()) {
            coroutineScope.launch { listenToForPublishedMessages() }
        }
    }

    inline fun <reified T : Any> subscribe(): Flow<T> = subscribe(T::class)

    private suspend fun listenToForPublishedMessages() =
        supervisorScope {
            for (message in publicationBuffer) {
                publishLock.withLock {
                    sendToSubscribers(message)
                    messageCache[messageCache::class] = message.payload
                }
            }
        }

    private suspend fun sendToSubscribers(message: BrokerMessage<*>) =
        supervisorScope {
            if (subscribers.isEmpty()) {
                Log.d("EventBroker-send", "No subscriptions were found.")
                return@supervisorScope
            }

            subscribers.values
                .filter { sub -> message.klass.isSubclassOf(sub.messageKlass) }
                .forEach { sub ->
                    ensureActive()
                    launch {
                        Log.d(
                            "EventBroker-send",
                            "Sending message of type " +
                                "'${sub.messageKlass}' and subtype '${message.payload::class}'.",
                        )
                        (sub.buffer as Channel<Any>).send(message.payload)
                    }
                }
        }

    fun subscribeToAll() = subscribe<Any>()

    suspend fun <M : Any> publish(
        message: M,
        asKlass: KClass<M>,
    ) = supervisorScope {
        publishLock.withLock {
            runCatching {
                Log.d("EventBroker-publish", "Publishing event of type '$asKlass'.")
                publicationBuffer.send(BrokerMessage(asKlass, message))
            }.onFailure { tr ->
                if (tr is CancellationException) {
                    ensureActive()
                }
                Log.d(
                    "EventBroker-publish",
                    "An error occurred while attempting to " +
                        "publish and event of type '$asKlass'.",
                    tr,
                )
            }
        }
    }

    fun <M : Any> tryPublish(
        message: M,
        asKlass: KClass<M>,
    ) = synchronized(subscriptionLock) {
        publicationBuffer.trySend(BrokerMessage(asKlass, message))
    }

    suspend inline fun <reified M : Any> publish(message: M) =
        publish(message = message, asKlass = M::class)

    inline fun <reified M : Any> tryPublish(message: M) =
        tryPublish(message = message, asKlass = M::class)
}

private data class BrokerSubscription<T : Any>(
    val messageKlass: KClass<T>,
    val buffer: Channel<T> = Channel(capacity = 8),
)

fun <T : Any> EventBroker.createEventFlow(
    klass: KClass<T>,
    predicate: (T) -> Boolean,
) = subscribe(messageKlass = klass).filter { message -> predicate(message) }

suspend fun <T : Any> EventBroker.waitForEvent(
    kClass: KClass<T>,
    predicate: (T) -> Boolean,
): T =
    createEventFlow(kClass, predicate)
        .first()

suspend fun <T : Any> EventBroker.onEvent(
    klass: KClass<T>,
    predicate: (T) -> Boolean,
    block: suspend (T) -> Unit,
) = createEventFlow(klass = klass, predicate = predicate)
    .first()
    .let { event -> block(event) }

suspend fun <T : Any> EventBroker.onEachEvent(
    klass: KClass<T>,
    predicate: (T) -> Boolean,
    block: suspend (T) -> Unit,
) = coroutineScope {
    createEventFlow(klass = klass, predicate = predicate)
        .onEach { event -> block(event) }
        .launchIn(this)
}

suspend inline fun <reified T : Any> EventBroker.waitForEvent(
    noinline predicate: (T) -> Boolean,
): T =
    createEventFlow(T::class, predicate)
        .first()

suspend inline fun <reified T : Any> EventBroker.waitForEvent(): T =
    createEventFlow(T::class, predicate = { true })
        .first()

suspend inline fun <reified T : Any> EventBroker.onEvent(
    noinline predicate: (T) -> Boolean,
    noinline block: suspend (T) -> Unit,
) = createEventFlow(klass = T::class, predicate = predicate)
    .first()
    .let { event -> block(event) }

suspend inline fun <reified T : Any> EventBroker.onEvent(noinline block: suspend (T) -> Unit) =
    onEachEvent(predicate = { true }, block = block)

suspend inline fun <reified T : Any> EventBroker.onEachEvent(
    noinline predicate: (T) -> Boolean,
    noinline block: suspend (T) -> Unit,
) = coroutineScope {
    createEventFlow(klass = T::class, predicate = predicate)
        .onEach { event -> block(event) }
        .launchIn(this)
}

suspend inline fun <reified T : Any> EventBroker.onEachEvent(noinline block: suspend (T) -> Unit) =
    onEachEvent(predicate = { true }, block = block)

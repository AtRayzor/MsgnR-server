package dev.timray.messager.services.events

import android.util.Log
import dev.timray.messager.di.AppCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface EventDispatcher {
    fun dispatch(event: Any)
}

internal interface DispatchedEventSource {
    val eventFlow: Flow<Any>
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<EventDispatcher>())
@ContributesBinding(AppScope::class, binding = binding<DispatchedEventSource>())
internal class EventDispatcherImpl(
    @AppCoroutineScope private val scope: CoroutineScope,
) : EventDispatcher,
    DispatchedEventSource {
    private val eventBuffers = ConcurrentHashMap<Uuid, Channel<Any>>()
    private val lockJob = Job()
    private val lock = Mutex()

    @OptIn(ExperimentalUuidApi::class)
    override val eventFlow: Flow<Any>
        get() {
            val id = Uuid.generateV7()

            return eventBuffers
                .getOrPut(id) {
                    Channel(capacity = Channel.UNLIMITED)
                }.receiveAsFlow()
                .onStart {
                    if (lockJob.isActive) {
                        lockJob.complete()
                    }
                }.onCompletion { eventBuffers.remove(id) }
                .distinctUntilChanged()
        }

    override fun dispatch(event: Any) {
        scope.launch {
            lock.withLock {
                eventBuffers.values.forEach { buffer ->
                    launch {
                        buffer.send(event)
                    }
                }
            }
        }
    }
}

package dev.timray.messager.services.connection

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.statetree.model.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

sealed interface NetworkEvent : Event {
    object ConnectionNotFound : NetworkEvent

    object ConnectionLost : NetworkEvent

    object ServerConnectionCheckPassed : NetworkEvent

    object ServerConnectionCheckFailed : NetworkEvent

    object ConnectionEstablished : NetworkEvent
}

interface NetworkEventSource {
    val eventFlow: Flow<NetworkEvent>
}

interface NetworkEventDispatcher {
    fun dispatch(event: NetworkEvent)
}

@Singleton
class NetworkEventExchange
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
    ) : NetworkEventDispatcher,
        NetworkEventSource {
        override val eventFlow: Flow<NetworkEvent>
            field = MutableSharedFlow<NetworkEvent>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

        override fun dispatch(event: NetworkEvent) {
            coroutineScope.launch {
                eventFlow.emit(event)
            }
        }
    }

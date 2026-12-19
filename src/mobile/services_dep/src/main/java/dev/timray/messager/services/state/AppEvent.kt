package dev.timray.messager.services.state

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.statetree.model.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AppEvent : Event

data class ErrorEvent(
    val message: String,
) : AppEvent

object ErrorResolvedEvent : AppEvent

sealed interface ConnectionEvent : AppEvent {
    object ConnectionLost : ConnectionEvent

    sealed interface ConnectionCheckEvent : ConnectionEvent

    object ConnectionNotFound : ConnectionCheckEvent

    object ConnectionConfirmed : ConnectionCheckEvent
}

interface AppEventDispatcher {
    fun dispatch(event: AppEvent)
}

interface AppEventSource {
    val eventFlow: Flow<AppEvent>
}

@Singleton
class AppEventExchange
    @Inject
    constructor(
        @AppCoroutineScope private val scope: CoroutineScope,
    ) : AppEventDispatcher,
        AppEventSource {
        override val eventFlow: Flow<AppEvent>
            field = MutableSharedFlow<AppEvent>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

        override fun dispatch(event: AppEvent) {
            scope.launch { eventFlow.emit(event) }
        }
    }

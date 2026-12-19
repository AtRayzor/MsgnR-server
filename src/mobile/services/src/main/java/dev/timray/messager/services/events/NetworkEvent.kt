package dev.timray.messager.services.events

import dev.timray.messager.di.AppCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope

internal sealed interface NetworkEvent : AppEvent {
    object ConnectionNotFound : NetworkEvent

    object ConnectionLost : NetworkEvent

    object ServerConnectionCheckPassed : NetworkEvent

    object ServerConnectionCheckFailed : NetworkEvent

    object ConnectionEstablished : NetworkEvent
}

internal interface NetworkEventSource : EventSource<NetworkEvent>

internal interface NetworkEventPublisher : EventPublisher<NetworkEvent>

@ContributesBinding(AppScope::class, binding = binding<NetworkEventSource>())
@ContributesBinding(AppScope::class, binding = binding<NetworkEventPublisher>())
@SingleIn(AppScope::class)
internal class NetworkEventBus(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
) : EventBus<NetworkEvent>(coroutineScope),
    NetworkEventPublisher,
    NetworkEventSource

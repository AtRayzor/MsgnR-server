package dev.timray.messager.services.state

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.AppEvent
import dev.timray.messager.services.events.EventBus
import dev.timray.messager.services.events.EventPublisher
import dev.timray.messager.services.events.EventSource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.reflect.KClass

sealed interface AppEventPublisher : EventPublisher<AppEvent>

sealed interface AppEventSource : EventSource<AppEvent>

suspend fun <E : AppEvent> AppEventSource.waitForEvent(
    key: Any,
    klass: KClass<E>,
    block: suspend (E) -> Unit,
) = subscribe(key)
    .filterIsInstance(klass)
    .first()
    .let { event -> block(event) }

suspend inline fun <reified E : AppEvent> AppEventSource.waitForEvent(
    key: Any,
    noinline block: suspend (E) -> Unit,
) = waitForEvent(key, E::class, block)

suspend fun <E : AppEvent> AppEventSource.onEachEvent(
    key: Any,
    klass: KClass<E>,
    block: suspend (E) -> Unit,
) = coroutineScope {
    subscribe(key)
        .filterIsInstance(klass)
        .onEach { event -> block(event) }
        .launchIn(this)
}

suspend inline fun <reified E : AppEvent> AppEventSource.onEachEvent(
    key: Any,
    noinline block: suspend (E) -> Unit,
) = onEachEvent(key, E::class, block)

/*@BindingContainer
@ContributesTo(AppScope::class)
object RedirectExchangeBindings {
    @Provides
    fun bindsToRedirectSource(
        @AppCoroutineScope scope: CoroutineScope,
    ): AppEventSource = AppEventExchange(scope)

    @Provides
    fun bindsToRedirectDispatcher(
        @AppCoroutineScope scope: CoroutineScope,
    ): AppEventDispatcher = AppEventExchange(scope)
}*/

@ContributesBinding(AppScope::class, binding = binding<AppEventSource>())
@ContributesBinding(AppScope::class, binding = binding<AppEventPublisher>())
@SingleIn(AppScope::class)
internal class AppEventBus(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
) : EventBus<AppEvent>(coroutineScope),
    AppEventSource,
    AppEventPublisher

package dev.timray.messager.services

import dev.timray.messager.di.AppCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance

interface AppMessage

interface AppMessageSource : MessageSource<AppMessage>

interface AppMessagePublisher : MessagePublisher<AppMessage>

@ContributesBinding(AppScope::class, binding = binding<AppMessagePublisher>())
@ContributesBinding(AppScope::class, binding = binding<AppMessageSource>())
@SingleIn(AppScope::class)
class AppMessageBus(
    @AppCoroutineScope coroutineScope: CoroutineScope,
) : MessageBus<AppMessage>(coroutineScope),
    AppMessageSource,
    AppMessagePublisher

inline fun <reified M : AppMessage> AppMessageSource.subscribe(id: Any): Flow<M> =
    subscribe(id, M::class)
        .filterIsInstance()

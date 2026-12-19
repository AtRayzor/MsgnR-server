package dev.timray.messager.services.remote.network.notification

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.EventBus
import dev.timray.messager.services.events.EventPublisher
import dev.timray.messager.services.events.EventSource
import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope

interface NotificationPublisher : EventPublisher<NotificationDto>

interface NotificationSource : EventSource<NotificationDto>

@ContributesBinding(AppScope::class, binding = binding<NotificationPublisher>())
@ContributesBinding(AppScope::class, binding = binding<NotificationSource>())
@SingleIn(AppScope::class)
internal class NotificationRequestBus(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
) : EventBus<NotificationDto>(coroutineScope),
    NotificationPublisher,
    NotificationSource

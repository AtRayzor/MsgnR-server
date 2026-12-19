package dev.timray.messager.services.notification

import dev.timray.messager.data.remote.dtos.notification.NotificationRequestDto
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationRequest
import dev.timray.messager.services.data.remote.mappings.toDTO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

interface NotificationRequestDispatcher {
    fun dispatch(request: NotificationRequest)
}

interface NotificationRequestSource {
    val notificationRequestFlow: Flow<NotificationRequestDto>
}

@Singleton
class NotificationRequestExchange
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
    ) : NotificationRequestDispatcher,
        NotificationRequestSource {
        override val notificationRequestFlow: Flow<NotificationRequestDto>
            field = MutableSharedFlow(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

        override fun dispatch(request: NotificationRequest) {
            coroutineScope.launch {
                notificationRequestFlow.emit(request.toDTO())
            }
        }
    }

package dev.timray.messager.services.remote.data.connections

import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import kotlinx.coroutines.flow.Flow

interface HubConnectionManager {
    val notificationSharedFlow: Flow<NotificationDto>

    val publicNotificationFlow: Flow<NotificationDto>

    suspend fun connect()

    suspend fun closeConnection()
}

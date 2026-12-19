package dev.timray.messager.services.data.connections

import android.util.Log
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationRequest
import dev.timray.messager.services.remote.data.connections.HubConnectionManager
import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.timray.srk.HubConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class HubConnectionManagerImpl(
    private val hubConnectionProvider: HubConnectionProvider,
) : HubConnectionManager {
    override val notificationSharedFlow: Flow<NotificationDto> =
        hubConnectionProvider
            .createFlow<NotificationRequest, String>(
                target = RECEIVE_NOTIFICATION_REQUEST,
                resultCallback = { request -> request.notificationId },
            ).distinctUntilChanged()
            .map { request -> request.toDTO() }

    override val publicNotificationFlow: Flow<NotificationDto> =
        hubConnectionProvider
            .createFlow<NotificationRequest, String>(
                target = RECEIVE_PUBLIC_NOTIFICATION_REQUEST,
                resultCallback = { request -> request.notificationId },
            ).distinctUntilChanged()
            .map { request -> request.toDTO() }

    override suspend fun connect() {
        if (hubConnectionProvider.hubConnection.state.value == HubConnectionState.CONNECTED) {
            return
        }

        Log.d("SignalR", "Starting connection.")
        hubConnectionProvider.connect()
    }

    override suspend fun closeConnection() {
        Log.d("SignalR", "Closing connection.")
        hubConnectionProvider.hubConnection.stop()
    }

    companion object {
        const val SUBMIT_CLIENT_ID = "submitClientIdAsync"
        const val RECEIVE_NOTIFICATION_REQUEST = "ReceiveNotificationRequestAsync"
        const val RECEIVE_PUBLIC_NOTIFICATION_REQUEST = "ReceivePublicNotificationAsync"
    }
}

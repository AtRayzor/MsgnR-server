package dev.timray.messager.connections

import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.TransportEnum
import dev.timray.messager.data.contracts.hub.ClientToServerMessage
import dev.timray.messager.data.contracts.hub.NewConversationNotification
import dev.timray.messager.data.contracts.hub.ServerToClientMessage
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch


class HubConnectionManager(private val hubConnection: HubConnection) {

    private val _connectionScope = CoroutineScope(Dispatchers.Default)
    private val _messagesSharedFlow = MutableSharedFlow<ServerToClientMessage>()
    private val _chatNotificationSharedFlow = MutableSharedFlow<NewConversationNotification>()
    val messagesShardFlow: SharedFlow<ServerToClientMessage> get() = _messagesSharedFlow
    val chatNotificationSharedFlow: SharedFlow<NewConversationNotification>
        get() = _chatNotificationSharedFlow


    init {
        hubConnection.on(
            RECEIVE_MESSAGE,
            { message ->
                dispatchMessage(message)
            },
            ServerToClientMessage::class.java
        )

        hubConnection.on(
            RECEIVE_NEW_CONVERSATION_NOTIFICATION,
            { notification ->
                dispatchChatNotifications(notification)
            },
            NewConversationNotification::class.java
        )

        startConnection()
    }

    private fun dispatchChatNotifications(chatNotificationMessage: NewConversationNotification) {
        _connectionScope.launch {
            _chatNotificationSharedFlow.emit(chatNotificationMessage)
        }
    }

   private fun dispatchMessage(message: ServerToClientMessage) {
        _connectionScope.launch {
            _messagesSharedFlow.emit(message)
        }
    }


    fun closeConnection() {
        _connectionScope.launch(Dispatchers.IO) {
            hubConnection.close()
        }
    }


    private fun startConnection() {

        _connectionScope.launch(Dispatchers.IO) {
            hubConnection.start()
        }
    }

    suspend fun sendMessage(message: ClientToServerMessage) {
        hubConnection.send(SEND_MESSAGE, message)
    }

    suspend fun attachToGroup(groupId: String) {
        hubConnection.send(ATTACH_TO_GROUP, groupId)
    }


    suspend fun detachFromGroup(groupId: String) {
        hubConnection.send(DETACH_FROM_GROUP, groupId)
    }

    companion object {
        private const val RECEIVE_NEW_CONVERSATION_NOTIFICATION: String =
            "ReceiveNewConversationNotification"
        private const val RECEIVE_MESSAGE: String = "ReceiveMessageAsync"

        private const val SEND_MESSAGE: String = "SendMessageAsync"

        private const val ATTACH_TO_GROUP: String = "AttachAsync"

        private const val DETACH_FROM_GROUP: String = "DetachAsync"

        fun factory(route: String, jwt: String): HubConnectionManager {
            val connection = HubConnectionBuilder.create(route)
                .withTransport(TransportEnum.WEBSOCKETS)
                .withAccessTokenProvider(Single.just(jwt))
                .build()

            return HubConnectionManager(connection)
        }
    }
}
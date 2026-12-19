package dev.timray.messager.services.data.remote.contracts.hub

sealed class ServerSentMessage {
    data class NewMessage(
        val message: ServerToClientMessage,
    ) : ServerSentMessage()

    data class NewConversation(
        val massage: NewConversationNotification,
    ) : ServerSentMessage()
}

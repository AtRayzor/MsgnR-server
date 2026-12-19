package dev.timray.messager.services.data.remote.contracts.hub

data class MessageReactionsNotificationMessage(
    val action: String,
    val messageId: String,
    val reactorId: String,
    val symbol: String,
)

package dev.timray.messager.core.chats

data class MessageReactionGroup(
    val symbol: String,
    val count: Int = 0,
    val reactorNames: List<String> = emptyList(),
)

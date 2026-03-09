package dev.timray.messager.services

import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.contracts.conversations.MessagesQueryEndpointResponseModel
import dev.timray.messager.data.contracts.hub.ClientToServerMessage
import dev.timray.messager.data.contracts.hub.ServerToClientMessage
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.data.mappings.toDTO
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


private const val refreshIntervalMillis: Long = 30_000

data class ChatMessagesState(
    val chatId: String?,
    val targetedUserId: String?,
    val messages: List<MessagesQueryEndpointResponseModel> = listOf()
)

@ViewModelScoped
class MessagesServiceFactory @Inject constructor(
    private val conversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager
) {
    fun create(chatId: String?, targetedUserId: String?) =
        MessagesService(
            chatId = chatId,
            targetedUserId = targetedUserId,
            conversationsRepository = conversationsRepository,
            hubConnectionManager = hubConnectionManager
        )
}

class MessagesService(
    private var chatId: String?,
    private val targetedUserId: String?,
    private val conversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager
) {
    private var _state = ChatMessagesState(chatId = chatId, targetedUserId = targetedUserId)
    private val _serviceScope = CoroutineScope(Dispatchers.Default)
    private val _messagesFlow = MutableSharedFlow<List<MessagesQueryResponseDto>>()
    val messagesFlow: SharedFlow<List<MessagesQueryResponseDto>> get() = _messagesFlow


    init {
        chatId.also {
            if (it == null) return@also
            load(it)
        }
    }

    fun load(id: String) {
        _serviceScope.launch {
            startRefreshLoop(id)
        }

        _serviceScope.launch {
            listenForMessages()
        }
    }

    suspend fun sendNew(message: ClientToServerMessage) {
        hubConnectionManager.sendMessage(message)
    }

    private suspend fun loadMessages(id: String) {
        val fetchAfter = _state.let { currentState ->
            if (currentState.messages.isNotEmpty())
                currentState.messages.maxBy { it.sentAt }.sentAt
            else 0
        }

        when (val response = conversationsRepository.fetchConversationMessages(id, fetchAfter)) {
            is RepositoryResponse.Success<List<MessagesQueryEndpointResponseModel>, *> ->
                loadAndDispatch(response.data)

            is RepositoryResponse.Error<*, *> ->
                error("Something went wrong while trying to load messages.")
        }
    }

    private suspend fun loadAndDispatch(messages: List<MessagesQueryEndpointResponseModel>) {
        val messages = messages
        _state = _state.copy(messages = messages)
        dispatch(messages.toDTOs())
    }

    private suspend fun dispatch(responseDTOs: List<MessagesQueryResponseDto>) {
        _messagesFlow.emit(responseDTOs)
    }

    private suspend fun startRefreshLoop(id: String) {
        var accumulator = -1

        while (true) {
            loadMessages(id)
            delay(refreshIntervalMillis)
        }
    }

    private suspend fun listenForMessages() {
        hubConnectionManager
            .messagesShardFlow
            .collect { message ->
                val updatedMessages =
                    normalizeMessagesList(_state.messages.insertMessage(message))
                _state = _state.copy(messages = updatedMessages)
                dispatch(updatedMessages.toDTOs())
            }
    }
}

private fun normalizeMessagesList(messages: List<MessagesQueryEndpointResponseModel>) =
    messages
        .groupBy { it.id }
        .map { group -> group.value.maxBy { it.sentAt } }
        .sortedBy { it.sentAt }

private fun ServerToClientMessage.toModel() = MessagesQueryEndpointResponseModel(
    id = conversationId,
    text = text,
    senderId = senderId,
    senderName = senderDisplayName,
    sentAt = sentAt,
    editedAt = editedAt
)

private fun List<MessagesQueryEndpointResponseModel>.insertMessage(message: ServerToClientMessage):
        List<MessagesQueryEndpointResponseModel> {
    val previous = takeWhile { it.sentAt < message.sentAt }

    if (previous.size == size) return this + message.toModel()
    val last = drop(previous.size + 1)

    return previous + message.toModel() + last
}

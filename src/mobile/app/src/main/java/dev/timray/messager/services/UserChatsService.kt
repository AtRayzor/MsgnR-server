package dev.timray.messager.services

import android.util.Log
import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import dev.timray.messager.data.contracts.hub.ServerToClientMessage
import dev.timray.messager.data.dtos.conversations.CreateConversationRequestDto
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.LocalStorageError
import dev.timray.messager.data.repositories.NetworkError
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.data.repositories.UnknownError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@ViewModelScoped
class UserChatsService @Inject constructor(
    private val userConversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager
) {
    private val _serviceScope = CoroutineScope(Dispatchers.Default)
    private var _chatModels: List<UserConversationsEndpointResponseModel> = listOf()

    private val _channel = Channel<List<UserConversationResponseDto>>()

    public val channel: ReceiveChannel<List<UserConversationResponseDto>> get() = _channel


    init {
        _serviceScope.launch {
            startRefreshLoop()
        }

        _serviceScope.launch {
            hubConnectionManager
                .chatNotificationSharedFlow
                .collect { loadChats() }
        }

        _serviceScope.launch {
            handleReceivedMessage()
        }
    }

    private suspend fun loadChats() {
        when (val response = userConversationsRepository.fetchUserConversations()) {
            is RepositoryResponse.Success<List<UserConversationsEndpointResponseModel>, RepositoryError> ->
                loadAndDispatch(response.data)

            is RepositoryResponse.Error<*, RepositoryError> -> {
                val msg = when(val error = response.error) {
                    is NetworkError.HttpError -> error.message
                    is NetworkError.IoError -> error.message
                    NetworkError.NoConnection -> "Bad connection."
                    NetworkError.Timeout -> "The connection timed out."
                    else -> "An unknown error occurred,"
                }

                Log.e("UserChatsService",  msg)
            }
        }
    }

    private suspend fun handleReceivedMessage() {
        _serviceScope.launch {
            hubConnectionManager
                .messagesShardFlow
                .collect {
                    loadAndDispatch(updateLatestMessage(it))
                }
        }
    }


    private fun updateLatestMessage(messageModel: ServerToClientMessage): List<UserConversationsEndpointResponseModel> {
        return _chatModels.let { models ->
            val index = models.indexOfFirst { it.id == messageModel.conversationId }
            if (index < 0) models
            val mutableModels = models.toMutableList()
            mutableModels[index] = models[index].copy(
                latestMessage = UserConversationsEndpointResponseModel.LatestMessageModel(
                    id = messageModel.messageId,
                    text = messageModel.text,
                    senderName = messageModel.senderDisplayName,
                    sentAt = messageModel.sentAt,
                    editedAt = messageModel.editedAt
                )
            )
            mutableModels.toList()
        }
    }

    private suspend fun loadAndDispatch(chats: List<UserConversationsEndpointResponseModel>) {
        _chatModels = chats
        _channel.send(chats.toDTOs())
    }

    private suspend fun startRefreshLoop() {
        var iterations = -1
        while (true) {
            if (++iterations % 10 == 0) {
                loadChats()
                continue
            }

            _channel.send(_chatModels.toList().toDTOs())
            delay(30_000)
        }
    }

    suspend fun addNewChat(dto: CreateConversationRequestDto) {
        val response = userConversationsRepository.createConversation(dto)

        if (response is RepositoryResponse.Success) {
            loadChats()
        }
    }
}
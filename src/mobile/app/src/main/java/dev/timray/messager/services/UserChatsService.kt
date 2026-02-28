package dev.timray.messager.services

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import dev.timray.messager.data.contracts.hub.NewConversationNotification
import dev.timray.messager.data.dtos.conversations.CreateConversationRequestDto
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@ViewModelScoped
class UserChatsService @Inject constructor(
    private val userConversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager
) {
    private val _serviceScope = CoroutineScope(Dispatchers.Default)
    private var _chatModels: List<UserConversationsEndpointResponseModel> = listOf()

    private val _notificationChannel: ReceiveChannel<NewConversationNotification> =
        hubConnectionManager.receiveNewChatNotifications()
    private val _channel = Channel<List<UserConversationResponseDto>>()

    public val channel: ReceiveChannel<List<UserConversationResponseDto>> get() = _channel


    init {
        _serviceScope.launch {
            startRefreshLoop()
        }

        _serviceScope.launch {
            _notificationChannel
                .receiveAsFlow()
                .collect { loadChats() }
        }
    }

    private suspend fun loadChats() {
        when (val response = userConversationsRepository.fetchUserConversations()) {
            is RepositoryResponse.Success<List<UserConversationsEndpointResponseModel>, RepositoryError> ->
                loadAndDispatch(response.data)

            is RepositoryResponse.Error<*, RepositoryError> -> error("Something went wrong.")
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
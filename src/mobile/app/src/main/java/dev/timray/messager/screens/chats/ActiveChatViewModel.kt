package dev.timray.messager.screens.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.contracts.hub.ClientToServerMessage
import dev.timray.messager.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.services.ActiveChatService
import dev.timray.messager.services.ActiveChatServiceFactory
import dev.timray.messager.services.MessagesService
import dev.timray.messager.services.MessagesServiceFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Clock


data class ActiveChatScreenState(
    val chatId: String?,
    val targetUserId: String?,
    val groupId: String? = null,
    val ownerId: String? = null,
    val inputMessageText: String = "",
    val errorMessage: String? = null,
    val groupName: String? = null,
    val memberIds: List<String> = listOf(),
    val messages: List<MessagesQueryResponseDto> = listOf(),
)

@HiltViewModel(assistedFactory = ActiveChatViewModel.Factory::class)
class ActiveChatViewModel @AssistedInject constructor(
    @Assisted key: AppNavDestination.ActiveChat,
    val activeChatServiceFactory: ActiveChatServiceFactory,
    val messagesServiceFactory: MessagesServiceFactory,
) : ViewModel() {
    private val messagesService: MessagesService =
        messagesServiceFactory.create(key.id, key.targetId)
    private val activeChatService: ActiveChatService =
        activeChatServiceFactory.create(key.id, key.targetId)

    private val _state =
        MutableStateFlow(ActiveChatScreenState(chatId = key.id, targetUserId = key.targetId))
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            messagesService
                .channel
                .receiveAsFlow()
                .collect { messages ->
                    _state.update { it.copy(messages = messages) }
                }
        }

        viewModelScope.launch {
            activeChatService
                .channel
                .receiveAsFlow()
                .collect { activeChatState ->
                    _state.update {
                        it.copy(
                            groupId = activeChatState.groupId,
                            ownerId = activeChatState.ownerId,
                            memberIds = activeChatState.memberIds ?: listOf()
                        )
                    }
                }
        }
    }

    fun setMembers(memberIds: List<String>) {
        _state.update { it.copy(memberIds = memberIds) }
    }

    fun updateMessageText(value: String) {
        _state.update { it.copy(inputMessageText = value) }
    }

    fun sendNewMessage() {
        val message = _state.value.let {
            ClientToServerMessage(
                id = null,
                conversationId = it.chatId,
                targetUserId = it.targetUserId,
                text = it.inputMessageText,
                sentAt = Clock.System.now().toEpochMilliseconds(),
                editedAt = null
            )
        }

        viewModelScope.launch {
            messagesService.sendNew(message)
        }

        _state.update { it.copy(inputMessageText = "") }
    }

    override fun onCleared() {
        viewModelScope.launch {
            activeChatService.cleanup()
        }

        super.onCleared()
    }

    @AssistedFactory
    interface Factory {
        fun create(
            key: AppNavDestination.ActiveChat
        ): ActiveChatViewModel
    }
}
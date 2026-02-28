package dev.timray.messager.services

import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActiveChatState(
    val chatId: String? = null,
    val targetedUserId: String?,
    val groupId: String? = null,
    val ownerId: String? = null,
    val memberIds: List<String>? = null
)


private const val dataRefreshIntervalMillis: Long = 60_000 * 5

@ViewModelScoped
class ActiveChatServiceFactory @Inject constructor(
    private val userConversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager,
    private val userManager: UserManager
) {
    fun create(
        chatId: String?,
        targetedUserId: String?,
    ) = ActiveChatService(
        chatId = chatId,
        targetedUserId = targetedUserId,
        userConversationsRepository = userConversationsRepository,
        hubConnectionManager = hubConnectionManager,
        userManager = userManager
    )
}

class ActiveChatService(
    chatId: String?,
    targetedUserId: String?,
    private val userConversationsRepository: ConversationsRepository,
    private val hubConnectionManager: HubConnectionManager,
    private val userManager: UserManager
) {

    private val _serviceScope = CoroutineScope(Dispatchers.Default)
    private var _state = ActiveChatState(chatId = chatId, targetedUserId = targetedUserId)
    private var _chatNotificationChannel = hubConnectionManager.receiveNewChatNotifications()
    private val _channel = Channel<ActiveChatState>()
    public val channel: ReceiveChannel<ActiveChatState> get() = _channel

    init {
        if (chatId != null) {
            load(chatId)
        }

        if (targetedUserId != null) {
            listenForNewConversation()
        }
    }

    suspend fun cleanup() {
        _state.also {
            if (it.chatId == null || it.groupId == null) return
            hubConnectionManager.detachFromGroup(it.groupId)
        }
    }

    private fun load(chatId: String) {
        _serviceScope.launch {
            startStatRefreshLoop(chatId)
        }
    }


    private fun listenForNewConversation() {
        _serviceScope.launch {
            _chatNotificationChannel
                .receiveAsFlow()
                .collect { notification ->
                    load(notification.conversationId)
                }
        }
    }

    private suspend fun startStatRefreshLoop(chatId: String) {
        while (true) {
            loadConversationInfo(chatId)
            delay(dataRefreshIntervalMillis)
        }
    }

    private suspend fun loadConversationInfo(chatId: String) {
        when (val response = userConversationsRepository.fetchConversation(chatId)) {
            is RepositoryResponse.Success<ConversationQueryResponseDto, *> -> {
                val userInfo = userManager.getOnboardedUserInfo()
                val data = response.data
                if (data.ownerId != userInfo.resourceId) return
                val updatedState = _state.copy(
                    targetedUserId = null,
                    groupId = data.groupId,
                    memberIds = data.groupMemberIds,
                    ownerId = data.ownerId,
                )
                _state = updatedState
                hubConnectionManager.attachToGroup(data.groupId)
                dispatch(updatedState)
            }

            is RepositoryResponse.Error<*, *> -> error("Something went wrong.")
        }
    }

    private suspend fun dispatch(activeChatState: ActiveChatState) {
        _channel.send(activeChatState)
    }
}
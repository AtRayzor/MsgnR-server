package dev.timray.messager.model.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.core.chats.DateMessagesGroup
import dev.timray.messager.core.chats.Message
import dev.timray.messager.data.contracts.conversations.SendMessageCommand
import dev.timray.messager.data.repositories.ImageRepository
import dev.timray.messager.data.repositories.ImageUploadType
import dev.timray.messager.data.repositories.LocalConversationRepository
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.services.ActiveChatService
import dev.timray.messager.services.ActiveChatServiceFactory
import dev.timray.messager.services.DefaultImageUploader
import dev.timray.messager.services.EmojisProvider
import dev.timray.messager.services.EmojisProviderImpl
import dev.timray.messager.services.ImageUploader
import dev.timray.messager.services.MessageReactionService
import dev.timray.messager.services.MessageReactionServiceImpl
import dev.timray.messager.services.MessagesService
import dev.timray.messager.services.MessagesServiceFactory
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

data class ActiveChatScreenState(
    val chatId: String?,
    val targetUserId: String?,
    val groupId: String? = null,
    val ownerId: String? = null,
    val inputMessageText: String = "",
    val inputMessageTarget: Message? = null,
    val messageSearchQuery: String = "",
    val searchQueryResults: List<DateMessagesGroup>? = null,
    val errorMessage: String? = null,
    val groupName: String? = null,
    val memberIds: List<String> = listOf(),
    val messages: List<DateMessagesGroup> = emptyList(),
) {
    val displayMessages = searchQueryResults ?: messages
}

@HiltViewModel(assistedFactory = ActiveChatViewModel.Factory::class)
class ActiveChatViewModel
    @AssistedInject
    constructor(
        @Assisted("key") key: ChatNavDestinationKey.ActiveChat,
        activeChatServiceFactory: ActiveChatServiceFactory,
        messagesServiceFactory: MessagesServiceFactory,
        imageRepository: ImageRepository,
        localConversationRepository: LocalConversationRepository,
        private val hubConnectionManager: HubConnectionManager,
        userManager: UserManager,
        navigator: Navigator,
        emojisProvider: EmojisProviderImpl,
    ) : ViewModel(),
        ImageUploader by DefaultImageUploader(
            imageRepository,
            userManager,
            navigator,
            ImageUploadType.MessageContent,
        ),
        EmojisProvider by emojisProvider,
        MessageReactionService by MessageReactionServiceImpl(
            conversationId = key.id,
            conversationsRepository = localConversationRepository,
        ) {
        private val _userResourceId = userManager.getOnboardedUserInfo().resourceId

        private val messagesService: MessagesService =
            messagesServiceFactory.create(key.id, key.targetId)
        private val activeChatService: ActiveChatService =
            activeChatServiceFactory.create(
                chatId = key.id,
                groupId = key.groupId,
                targetedUserId = key.targetId,
                hubConnectionManager = hubConnectionManager,
            )
        private val _state =
            MutableStateFlow(
                ActiveChatScreenState(
                    chatId = key.id,
                    targetUserId = key.targetId,
                    groupName = key.groupName,
                ),
            )
        val state = _state.asStateFlow()

        init {
            viewModelScope.launch(Dispatchers.Default) {
                messagesService
                    .messagesFlow
                    .collect { messages ->
                        _state.update { it.copy(messages = messages) }
                    }
            }

            viewModelScope.launch(Dispatchers.Default) {
                activeChatService
                    .sharedFlow
                    .collect { activeChatState ->
                        _state.update {
                            it.copy(
                                groupId = activeChatState.groupId,
                                ownerId = activeChatState.ownerId,
                                memberIds = activeChatState.memberIds ?: listOf(),
                            )
                        }
                    }
            }
        }

        fun setMembers(memberIds: List<String>) {
            _state.update { it.copy(memberIds = memberIds) }
        }

        fun appendToMessageText(input: String) {
            updateMessageText(_state.value.inputMessageText + input)
        }

        fun updateMessageText(value: String) {
            _state.update { it.copy(inputMessageText = value) }
        }

        fun setReplyTarget(targetId: String) {
            _state.update { currentState ->
                currentState.copy(
                    inputMessageTarget =
                        currentState
                            .messages
                            .flatMap { it.messages }
                            .lastOrNull { it.id == targetId },
                )
            }
        }

        fun removeReplyTarget() {
            _state.update { it.copy(inputMessageTarget = null, inputMessageText = "") }
        }

        fun updateMessageSearchQuery(query: String) {
            val searchResults =
                if (query.isNotEmpty()) {
                    messagesService.search(query)
                } else {
                    null
                }
            _state.update { it.copy(messageSearchQuery = query, searchQueryResults = searchResults) }
        }

        fun sendNewMessage() {
            val message =
                _state.value.let {
                    SendMessageCommand(
                        id = null,
                        conversationId = it.chatId,
                        targetUserId = it.targetUserId,
                        senderResourceId = _userResourceId,
                        text = it.inputMessageText,
                        parentId = it.inputMessageTarget?.id,
                        sentAt = Clock.System.now().toEpochMilliseconds(),
                        editedAt = null,
                    )
                }

            viewModelScope.launch {
                messagesService.sendNew(message)

                _state.update { it.copy(inputMessageText = "") }
            }

            viewModelScope.launch {
                hubConnectionManager.notificationSharedFlow.collect {
                    submitImages(resourceId = it.messageId)
                }
            }
        }

        override fun onCleared() {
            activeChatService.cleanup()
            messagesService.cleanup()
            super.onCleared()
        }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: ChatNavDestinationKey.ActiveChat,
            ): ActiveChatViewModel
        }
    }

package dev.timray.messager.services

import dev.timray.messager.data.remote.dtos.messages.MessageQueryResponseDto

data class InternalChatMessagesState(
    val chatId: String?,
    val targetedUserId: String?,
    val messages: List<MessageQueryResponseDto> = emptyList(),
    val commentMap: Map<String, MessageQueryResponseDto> = emptyMap(),
)

/*@ViewModelScoped
class MessagesServiceFactory
    @Inject
    constructor(
        private val localConversationRepository: LocalConversationRepository,
        private val hubConnectionManager: HubConnectionManager,
    ) {
        fun create(
            chatId: String?,
            targetedUserId: String?,
        ) = MessagesService(
            chatId = chatId,
            targetedUserId = targetedUserId,
            conversationsRepository = localConversationRepository,
            hubConnectionManager = hubConnectionManager,
        )
    }

class MessagesService(
    private val chatId: String?,
    private val targetedUserId: String?,
    private val conversationsRepository: LocalConversationRepository,
    private val hubConnectionManager: HubConnectionManager,
    defaultContext: CoroutineContext = Dispatchers.Default,
) {
    private var _state = InternalChatMessagesState(chatId = chatId, targetedUserId = targetedUserId)
    private val _serviceScope = CoroutineScope(defaultContext)
    private var _collectMessagesJob: Job? = null
    private val _messagesFlow = MutableSharedFlow<List<DateMessagesGroup>>()
    val messagesFlow: SharedFlow<List<DateMessagesGroup>> get() = _messagesFlow

    init {
        chatId.also {
            if (it == null) return@also
            _serviceScope.launch(defaultContext) { load(it) }
        }
    }

    private suspend fun load(id: String) {
        loadMessages(id)
    }

    fun search(query: String) =
        _state.messages.let { currentMessages ->
            val queryLower = query.lowercase()
            val keywords = query.split(Regex("\\s+"))
            val exactMatches = currentMessages.filter { it.text.lowercase().contains(queryLower) }
            val keywordMatches =
                currentMessages.filter { message ->
                    keywords.fold(false) { acc, kw ->
                        acc ||
                            message.text.contains(kw) ||
                            message.senderName?.lowercase()?.contains(kw) ?: false
                    }
                }

            (exactMatches + keywordMatches)
                .groupBy { it.id }
                .map { it.value.last() }
                .toDTO()
                .toDisplayModel()
                .toDateGroups()
        }

    suspend fun sendNew(message: SendMessageCommand) {
        conversationsRepository.sendMessage(message)
    }

    fun cleanup() {
        _collectMessagesJob?.cancel()
    }

    private suspend fun loadMessages(id: String) =
        coroutineScope {
            conversationsRepository
                .fetchConversationMessages(id)
                .collect(
                    onError = {
                        Log.e("MessagesService", "An error occurred while trying to load messages")
                    },
                ) {
                    loadAndDispatch(it)
                }
        }

    private suspend fun loadAndDispatch(messages: List<MessageResponseModel>) {
        _state = updateState(messages)
        dispatch(
            _state.messages
                .mapToDTOs(_state.commentMap)
                .toDisplayModel()
                .toDateGroups(),
        )
    }

    private suspend fun dispatch(groups: List<DateMessagesGroup>) {
        _messagesFlow.emit(groups)
    }

    private fun updateState(messages: List<MessageResponseModel>): InternalChatMessagesState =
        _state.let { currentState ->
            val updatedMap = updateCommentMap(messages, currentState.messages)
            val updatedMessages = normalizeMessagesList(messages)
            currentState.copy(commentMap = updatedMap, messages = updatedMessages)
        }

    private fun updateCommentMap(
        newMessages: List<MessageResponseModel>,
        currentMessages: List<MessageResponseModel>,
    ): Map<String, MessageResponseModel> {
        val map = _state.commentMap.toMutableMap()

        newMessages.forEach { message ->
            if (message.parentId == null) return@forEach
            val parentMessage = currentMessages.lastOrNull() ?: return@forEach
            map[message.id] = parentMessage
        }

        return map
    }
}

private fun normalizeMessagesList(messages: List<MessageResponseModel>) =
    messages
        .groupBy { it.id }
        .map { group -> group.value.maxBy { it.sentAt } }
        .sortedBy { it.sentAt }

fun List<MessageResponseModel>.mapToDTOs(commentMap: Map<String, MessageResponseModel>) =
    map {
        val parent = commentMap[it.id]
        if (parent != null) {
            it.toDTO().copy(parentMessage = parent.toDTO())
        } else {
            it.toDTO()
        }
    }*/

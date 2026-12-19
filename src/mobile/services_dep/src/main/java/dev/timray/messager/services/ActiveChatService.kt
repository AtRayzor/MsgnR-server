package dev.timray.messager.services

data class ActiveChatState(
    val chatId: String? = null,
    val targetedUserId: String?,
    val groupId: String? = null,
    val ownerId: String? = null,
    val memberIds: List<String>? = null,
)

/*@ViewModelScoped
class ActiveChatServiceFactory
    @Inject
    constructor(
        private val localConversationRepository: LocalConversationRepository,
        private val navigator: Navigator,
    ) {
        fun create(
            chatId: String?,
            targetedUserId: String?,
            groupId: String?,
            hubConnectionManager: HubConnectionManager,
            defaultContext: CoroutineContext = Dispatchers.Default,
        ): ActiveChatService {
            if (chatId != null && groupId != null && targetedUserId == null) {
                return create(
                    chatId = chatId,
                    groupId = groupId,
                    hubConnectionManager = hubConnectionManager,
                    defaultContext = defaultContext,
                )
            }

            if (targetedUserId != null && chatId == null) {
                return createForTargetUser(
                    targetedUserId,
                    hubConnectionManager = hubConnectionManager,
                    defaultContext = defaultContext,
                )
            }

            error("Invalid chat.")
        }

        private fun createForTargetUser(
            targetedUserId: String,
            hubConnectionManager: HubConnectionManager,
            defaultContext: CoroutineContext = Dispatchers.Default,
        ) = ActiveChatWithTargetedUserService(
            targetedUserId = targetedUserId,
            userConversationsRepository = localConversationRepository,
            navigator = navigator,
            hubConnectionManager = hubConnectionManager,
            serviceScope = CoroutineScope(defaultContext),
        )

        private fun create(
            chatId: String,
            groupId: String,
            hubConnectionManager: HubConnectionManager,
            defaultContext: CoroutineContext,
        ) = ActiveChatWithIdService(
            chatId = chatId,
            groupId = groupId,
            userConversationsRepository = localConversationRepository,
            hubConnectionManager = hubConnectionManager,
            serviceScope = CoroutineScope(defaultContext),
        )
    }

interface ActiveChatService {
    val sharedFlow: SharedFlow<ActiveChatState>

    fun cleanup()
}

private class ActiveChatWithTargetedUserService(
    private val targetedUserId: String,
    private val userConversationsRepository: LocalConversationRepository,
    private val navigator: Navigator,
    private val hubConnectionManager: HubConnectionManager,
    serviceScope: CoroutineScope,
) : ActiveChatService {
    private val _listenForNewConversationJob: Job
    private val _state =
        MutableStateFlow(ActiveChatState(chatId = null, targetedUserId = targetedUserId))

    private val userId get() = _state.value.targetedUserId

    override val sharedFlow: SharedFlow<ActiveChatState>
        get() = _state

    init {

        _listenForNewConversationJob = serviceScope.launch { load() }
    }

    private suspend fun load() =
        coroutineScope {
            launch {
                val pair =
                    suspendCancellableCoroutine<Pair<String, String>?> { continuation ->
                        val p = userConversationsRepository.queryByMember(targetedUserId)
                        continuation.resume(p)
                    } ?: return@launch
                val (conversationId, groupId) = pair

                withContext(Dispatchers.Main) {
                    navigator.navigate {
                        updateStack { backstack ->
                            backstack
                                .filter { it !is ChatNavDestinationKey.ActiveChat }
                                .push(
                                    ChatNavDestinationKey.ActiveChat(
                                        id = conversationId,
                                        groupId = groupId,
                                    ),
                                )
                        }
                    }
                }
            }

            launch {
                listenForNewConversation()
            }
        }

    override fun cleanup() {
        _listenForNewConversationJob.cancel()
    }

    private suspend fun listenForNewConversation() =
        coroutineScope {
            userConversationsRepository.queryLatestAsFlow().collect { chat ->
                if (!chat.groupMemberIds.contains(userId)) return@collect

                navigator.navigate {
                    updateStack {
                        it.push(
                            ChatNavDestinationKey.ActiveChat(
                                id = chat.id,
                                groupName = chat.groupName,
                                groupId = chat.groupId,
                            ),
                        )
                    }
                }
            }
        }
}

private class ActiveChatWithIdService(
    chatId: String,
    private val groupId: String,
    private val userConversationsRepository: LocalConversationRepository,
    private val hubConnectionManager: HubConnectionManager,
    private val serviceScope: CoroutineScope,
) : ActiveChatService {
    private val _state = MutableStateFlow(ActiveChatState(chatId = chatId, targetedUserId = null))
    private val _loadChatJob: Job

    override val sharedFlow: SharedFlow<ActiveChatState>
        get() = _state

    init {
        _loadChatJob = serviceScope.launch { load(chatId) }
    }

    override fun cleanup() {
        _loadChatJob.cancel()
    }

    private suspend fun load(chatId: String) =
        coroutineScope {
            launch {
                loadConversationInfo(chatId)
            }
        }

    private suspend fun loadConversationInfo(chatId: String) =
        coroutineScope {
            userConversationsRepository.fetchConversation(chatId).collect { chat ->
                _state.update {
                    it.copy(ownerId = chat.ownerId, memberIds = chat.groupMemberIds)
                }
            }
        }
}*/

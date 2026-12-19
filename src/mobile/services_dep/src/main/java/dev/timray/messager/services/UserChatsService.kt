package dev.timray.messager.services

/*@ViewModelScoped
class UserChatsService
    @Inject
    constructor(
        val localConversationRepository: LocalConversationRepository,
        private val hubConnectionManager: HubConnectionManager,
        userManager: UserManager,
    ) {
        private val user = userManager.getOnboardedUserInfo()
        private val _serviceScope = CoroutineScope(Dispatchers.Default)
        private var _chatModels: List<UserConversationsEndpointResponseModel> = listOf()

        private val _conversationFlow = MutableSharedFlow<List<UserConversationResponseDto>>()
        val conversationFlow: SharedFlow<List<UserConversationResponseDto>>
            get() = _conversationFlow

        init {
            _serviceScope.launch {
                loadChats()
            }
        }

        private suspend fun loadChats() =
            coroutineScope {
                launch {
                    val flows = localConversationRepository.fetchUserConversations()
                    flows.collect { loadAndDispatch(it) }
                }
            }

        private suspend fun loadAndDispatch(chats: List<UserConversationsEndpointResponseModel>) {
            _chatModels = chats
            _conversationFlow.emit(chats.toDTO().normalize(user.resourceId))
        }

        suspend fun addNewChat(dto: CreateConversationRequestDto) {
            val response = localConversationRepository.createConversation(dto)

            if (response is RepositoryResponse.Success) {
                loadChats()
            }
        }
    }

private fun List<UserConversationResponseDto>.normalize(accountResourceId: String) =
    map { dto ->
        if (dto.members.size != 2 || !dto.group.name.isNullOrEmpty()) {
            dto
        } else {
            val otherMember = dto.members.first { it.memberId == accountResourceId }

            val updatedGroup = dto.group.copy(name = otherMember.displayName)
            dto.copy(group = updatedGroup)
        }
    }*/

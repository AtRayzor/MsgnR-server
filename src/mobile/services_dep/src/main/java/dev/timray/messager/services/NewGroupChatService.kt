package dev.timray.messager.services

/*@ViewModelScoped
class NewGroupChatService
    @Inject
    constructor(
        private val localConversationRepository: LocalConversationRepository,
        private val userManager: UserManager,
        private val navigator: Navigator,
    ) {
        suspend fun newGroupChat(
            initialMemberIds: List<String>,
            groupName: String,
        ) {
            val userInfo = userManager.getOnboardedUserInfo()
            val memberIds =
                if (initialMemberIds.contains(userInfo.resourceId)) {
                    initialMemberIds
                } else {
                    initialMemberIds + userInfo.resourceId
                }

            val dto =
                CreateConversationRequestDto(
                    ownerId = userInfo.resourceId,
                    initialMemberIds = memberIds,
                    groupName = groupName,
                )

            when (localConversationRepository.createConversation(dto)) {
                is RepositoryResponse.Success<CreateConversationResponseDto, *> -> {
                    navigator.navigate {
                        updateStack { it.dropLast() }
                    }
                }

                is RepositoryResponse.Error<*, RepositoryError> -> {}
            }
        }
    }*/

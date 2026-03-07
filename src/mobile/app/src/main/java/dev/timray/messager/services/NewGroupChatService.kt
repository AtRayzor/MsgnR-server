package dev.timray.messager.services

import dagger.hilt.android.scopes.ViewModelScoped
import dev.timray.messager.data.dtos.conversations.CreateConversationRequestDto
import dev.timray.messager.data.dtos.conversations.CreateConversationResponseDto
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.Navigator
import javax.inject.Inject

@ViewModelScoped
class NewGroupChatService @Inject constructor(
    private val conversationsRepository: ConversationsRepository,
    private val userManager: UserManager,
    private val navigator: Navigator,
) {
    suspend fun newGroupChat(initialMemberIds: List<String>, groupName: String) {
        val userInfo = userManager.getOnboardedUserInfo()
        val memberIds =
            if (initialMemberIds.contains(userInfo.resourceId))
                initialMemberIds
            else initialMemberIds + userInfo.resourceId

        val dto = CreateConversationRequestDto(
            ownerId = userInfo.resourceId,
            initialMemberIds = memberIds,
            groupName = groupName
        )

        when (conversationsRepository.createConversation(dto)) {
            is RepositoryResponse.Success<CreateConversationResponseDto, *> -> {
                navigator.navigate {
                    updateStack(AppBackStackKey) { pop() }
                }
            }

            is RepositoryResponse.Error<*, RepositoryError> -> {}
        }
    }
}
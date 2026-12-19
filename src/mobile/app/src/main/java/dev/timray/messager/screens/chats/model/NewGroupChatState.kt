package dev.timray.messager.screens.chats.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationDto
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewGroupChatState(
    val groupName: String = "",
    val groupNameError: String? = null,
    val selectedMemberIds: List<String> = listOf(),
    val errorMessage: String? = null,
) {
    val hasGroupNameError: Boolean get() = errorMessage != null
    val isReadyToSubmit =
        errorMessage.isNullOrEmpty() &&
            groupNameError.isNullOrEmpty() &&
            selectedMemberIds.isNotEmpty()
}

sealed interface NewGroupChatIntent {
    data class UpdateGroupName(
        val name: String,
    ) : NewGroupChatIntent

    data class AddOrRemoveMember(
        val memberId: String,
    ) : NewGroupChatIntent

    object Submit : NewGroupChatIntent
}

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class NewGroupChatViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val localRepository: LocalConversationRepository,
    private val idsProvider: UserIdsProvider,
) : IntentHandlerViewModelBase<NewGroupChatState, NewGroupChatIntent>(viewModelScope) {
    private val resourceId
        get() = idsProvider.getResourceId()

    override val state: StateFlow<NewGroupChatState>
        field = MutableStateFlow(NewGroupChatState())

    override fun handle(intent: NewGroupChatIntent) {
        when (intent) {
            is NewGroupChatIntent.AddOrRemoveMember -> {
                state.update { current ->
                    if (current.selectedMemberIds.contains(intent.memberId)) {
                        current.copy(
                            selectedMemberIds =
                                current.selectedMemberIds.filter { id ->
                                    id !=
                                        intent.memberId
                                },
                        )
                    } else {
                        current.copy(
                            selectedMemberIds = current.selectedMemberIds + intent.memberId,
                        )
                    }
                }
            }

            NewGroupChatIntent.Submit -> {
                val dto =
                    state.value.let { state ->

                        LocalCreateConversationDto(
                            ownerId = resourceId,
                            groupName = state.groupName,
                            otherMemberIds = state.selectedMemberIds,
                            userMemberId = resourceId,
                        )
                    }

                viewModelScope.launch { localRepository.insertNew(dto) }
            }

            is NewGroupChatIntent.UpdateGroupName -> {
                state.update { current ->
                    current.copy(groupName = intent.name)
                }
            }
        }
    }
}

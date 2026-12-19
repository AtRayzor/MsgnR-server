package dev.timray.messager.model.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.services.NewGroupChatService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewGroupChatState(
    val groupName: String = "",
    val groupNameError: String? = null,
    val selectedMemberIds: List<String> = listOf(),
    val errorMessage: String? = null
) {
    val hasGroupNameError: Boolean get() = errorMessage != null
    val isReadyToSubmit =
        errorMessage.isNullOrEmpty()
                && groupNameError.isNullOrEmpty()
                && selectedMemberIds.isNotEmpty()
}

@HiltViewModel(assistedFactory = NewGroupChatViewModel.Factory::class)
internal class NewGroupChatViewModel @AssistedInject constructor(
    @Assisted("key") key: ChatNavDestinationKey.NewGroupChat,
    private val newGroupChatService: NewGroupChatService
) : ViewModel() {
    private val _state = MutableStateFlow(NewGroupChatState())
    val state: StateFlow<NewGroupChatState> get() = _state

    init {
        _state.update {
            if (it.groupName.isNotEmpty()) it else it.copy(errorMessage = "Group name is required.")
        }
    }

    fun updatedGroupName(value: String) {
        _state.update {
            val errorMessage = if (value.isEmpty()) "Group name is required." else null
            it.copy(groupName = value, errorMessage = errorMessage)
        }
    }

    fun addOrRemoveMember(memberId: String) = _state.update { currentState ->
        val updatedMemberIds = if (currentState.selectedMemberIds.contains(memberId)) {
            currentState.selectedMemberIds.filter { it != memberId }
        } else {
            currentState.selectedMemberIds + memberId
        }

        currentState.copy(selectedMemberIds = updatedMemberIds)
    }

    fun submit() {
        _state.value.also { currentState ->
            if (currentState.groupName.isEmpty()) {
                _state.value = currentState.copy(errorMessage = "The group name is required.")
                return
            }

            if (currentState.selectedMemberIds.isEmpty()) {
                _state.value =
                    currentState.copy(errorMessage = "At least one group member is required.")
                return
            }
        }

        viewModelScope.launch {
            _state.value.also { currentState ->
                newGroupChatService.newGroupChat(
                    initialMemberIds = currentState.selectedMemberIds,
                    groupName = currentState.groupName,
                )
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("key")
            key: ChatNavDestinationKey.NewGroupChat = ChatNavDestinationKey.NewGroupChat
        ): NewGroupChatViewModel
    }
}
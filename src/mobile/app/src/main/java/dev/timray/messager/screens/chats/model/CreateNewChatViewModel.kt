package dev.timray.messager.screens.chats.model

import androidx.lifecycle.ViewModel
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.zacsweers.metro.Assisted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class CreateNewChatStatus {
    IN_PROGRESS,
    SUCCESS,
    FAILURE,
}

data class CreateNewChatState(
    val groupName: String? = null,
    val initialMemberIds: List<String> = emptyList(),
    val status: CreateNewChatStatus = CreateNewChatStatus.IN_PROGRESS,
)

class CreateNewChatViewModel(
    @Assisted groupName: String?,
    @Assisted initialMemberIds: List<String>,
    @ViewModelMainCoroutineScope private val scope: CoroutineScope,
    private val localRepository: LocalConversationRepository,
    private val idsProvider: UserIdsProvider,
) : ViewModel(viewModelScope = scope) {
    val state: StateFlow<CreateNewChatState>
        field =
        MutableStateFlow(
            CreateNewChatState(
                groupName = groupName,
                initialMemberIds = initialMemberIds,
            ),
        )

    init {
    }
}

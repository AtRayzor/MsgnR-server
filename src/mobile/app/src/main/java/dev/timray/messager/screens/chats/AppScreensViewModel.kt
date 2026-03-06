package dev.timray.messager.screens.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.connections.HubConnectionManager
import dev.timray.messager.data.contracts.contacts.ContactsQueryEndpointResponseModel
import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import dev.timray.messager.data.contracts.hub.NewConversationNotification
import dev.timray.messager.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.data.dtos.conversations.CreateConversationRequestDto
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.repositories.AddressBookRepository
import dev.timray.messager.data.repositories.ConversationsRepository
import dev.timray.messager.data.repositories.RepositoryError
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.BackStackKey
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.services.UserChatsService
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppScreensState(
    val userResourceId: String,
    val activeChats: List<UserConversationResponseDto> = listOf(),
    val contacts: List<ContactQueryResponseDto> = listOf(),
)

@HiltViewModel(assistedFactory = AppScreensViewModel.Factory::class)
class AppScreensViewModel @AssistedInject constructor(
    @Assisted("backStackKey") backStackKey: AppBackStackKey,
    private val navigator: Navigator,
    private val contactsRepository: AddressBookRepository,
    private val userManager: UserManager,
    private val userChatsService: UserChatsService,
) : ViewModel() {
    private val _state: MutableStateFlow<AppScreensState> =
        MutableStateFlow(AppScreensState(userResourceId = userManager.getOnboardedUserInfo().resourceId))

    val state: StateFlow<AppScreensState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            userChatsService.channel
                .receiveAsFlow()
                .collect { chats -> _state.update { it.copy(activeChats = chats) } }
        }

        viewModelScope.launch {
            loadContacts()
        }
    }

    fun requestSignOut() {
        viewModelScope.launch {
            userManager.signOut()
        }
    }

    fun addNewChat(targetId: String) {
        navigator.navigate {
            updateStack(AppBackStackKey) {
                push(AppNavDestination.ActiveChat(targetId = targetId))
            }
        }
    }

    fun addNewChat(ownerId: String, initialMemberIds: List<String>, groupName: String) {
        val dto = CreateConversationRequestDto(
            ownerId = ownerId,
            initialMemberIds = initialMemberIds,
            groupName = groupName
        )

        viewModelScope.launch {
            userChatsService.addNewChat(dto)
        }
    }

    suspend fun loadContacts() {
        when (val response = contactsRepository.fetchUserContacts()) {
            is RepositoryResponse.Success<List<ContactsQueryEndpointResponseModel>, RepositoryError> ->
                _state.update { it.copy(contacts = response.data) }

            is RepositoryResponse.Error<*, RepositoryError> ->
                error("Something when wrong while trying to access contacts")
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("backStackKey") backStackKey: AppBackStackKey = AppBackStackKey
        ): AppScreensViewModel
    }
}
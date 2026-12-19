package dev.timray.messager.model.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.data.remote.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.data.remote.dtos.conversations.CreateConversationCommandDto
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.services.AddressBookService
import dev.timray.messager.services.UserChatsService
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppScreensState(
    val userResourceId: String,
    val activeChats: List<UserConversationResponseDto> = listOf(),
    val contacts: List<ContactQueryResponseDto> = listOf(),
)

@HiltViewModel(assistedFactory = AppScreensViewModel.Factory::class)
class AppScreensViewModel
    @AssistedInject
    constructor(
        @Assisted("backStackKey") backStackKey: AppNavEntryGroup.Chats,
        private val navigator: Navigator,
        private val userManager: UserManager,
        private val userChatsService: UserChatsService,
        private val addressBookService: AddressBookService,
    ) : ViewModel() {
        private val _state: MutableStateFlow<AppScreensState> =
            MutableStateFlow(AppScreensState(userResourceId = userManager.getOnboardedUserInfo().resourceId))
        private val _initJob = viewModelScope.launch { initialize() }

        val state: StateFlow<AppScreensState> = _state.asStateFlow()

        fun removeContact(contactId: String) {
            viewModelScope.launch {
                addressBookService.removeContact(contactId)
            }
        }

        fun requestSignOut() {
            viewModelScope.launch {
                userManager.signOut()
            }
        }

        fun addNewChat(targetId: String) {
            navigator.navigate {
                updateStack {
                    it.push(ChatNavDestinationKey.ActiveChat(targetId = targetId))
                }
            }
        }

        fun addNewChat(
            ownerId: String,
            initialMemberIds: List<String>,
            groupName: String,
        ) {
            val dto =
                CreateConversationCommandDto(
                    ownerId = ownerId,
                    initialMemberIds = initialMemberIds,
                    groupName = groupName,
                )

            viewModelScope.launch {
                userChatsService.addNewChat(dto)
            }
        }

        private suspend fun initialize() =
            coroutineScope {
                launch {
                    userChatsService
                        .conversationFlow
                        .collect { chats -> _state.update { it.copy(activeChats = chats) } }
                }

                launch {
                    addressBookService.contactsFlow
                        .collect { contacts ->
                            _state.update { it.copy(contacts = contacts) }
                        }
                }
            }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("backStackKey") backStackKey: AppNavEntryGroup.Chats = AppNavEntryGroup.Chats,
            ): AppScreensViewModel
        }
    }

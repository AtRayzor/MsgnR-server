package dev.timray.messager.model.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.app.InjectableDispatchers
import dev.timray.messager.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.services.AddressBookService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactsSearchState(
    val searchQuery: String = "",
    val queryType: String = "Email",
    val searchResults: List<ContactQueryResponseDto> = listOf(),
    val errorMessage: String? = null,
    val updateCount: Int = 0,
    val activeContactIds: List<String> = listOf(),
)

@HiltViewModel(assistedFactory = ContactsSearchViewModel.Factory::class)
class ContactsSearchViewModel @AssistedInject constructor(
    @Assisted("key") key: AddressBookNavDestinationKey.ContactsSearch,
    val addressBookService: AddressBookService,
    dispatchers: InjectableDispatchers,
) : ViewModel() {
    private val _defaultContext = dispatchers.default
    private val _state = MutableStateFlow(ContactsSearchState())
    val state: StateFlow<ContactsSearchState> get() = _state

    init {
        viewModelScope.launch(_defaultContext) {
            addressBookService.contactsFlow.collect { contacts ->
                _state.update { currentState ->
                    currentState.copy(activeContactIds = contacts.map { it.id }
                    )
                }
            }
        }
    }

    fun addContact(contactId: String) {
        viewModelScope.launch(_defaultContext) {
            addressBookService.addContact(contactId)
        }
    }

    fun removeContact(contactId: String) {
        viewModelScope.launch(_defaultContext) {
            addressBookService.removeContact(contactId)
        }
    }

    fun updateQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun updateQueryType(queryType: String) {
        _state.update { it.copy(queryType = queryType) }
    }

    fun submitSearchQuery() {
        viewModelScope.launch(_defaultContext) {
            val results = _state.value.let {
                addressBookService.searchForNewContacts(
                    query = it.searchQuery,
                    queryType = it.queryType,
                )
            }

            _state.update {

                val errorMessage =
                    if (results.isEmpty()) buildErrorMessage(it)
                    else null

                it.copy(
                    searchResults = results,
                    updateCount = it.updateCount + 1,
                    errorMessage = errorMessage,
                )
            }
        }
    }

    companion object {
        private fun buildErrorMessage(state: ContactsSearchState): String? {
            return when (state.queryType) {
                "Email", "" -> {
                    "No user was found with an email address matching ${state.searchQuery}."
                }

                "Name" -> {
                    "No user was found with a name matching ${state.searchQuery}."
                }

                "Phone" -> {
                    "No user was found with a phone number matching ${state.searchQuery}."
                }

                else -> null
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("key") key: AddressBookNavDestinationKey.ContactsSearch = AddressBookNavDestinationKey.ContactsSearch
        ): ContactsSearchViewModel
    }
}

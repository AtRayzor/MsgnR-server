package dev.timray.messager.model

import dev.timray.messager.components.contacts.ContactsSearchState
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

interface ContactSearchViewModelMixin {
    val contactSearchState: StateFlow<ContactsSearchState>
}

sealed interface ContactSearchIntent {
    data class QueryChange(
        val query: String,
    ) : ContactSearchIntent

    data class QueryTypeChange(
        val queryType: String,
    ) : ContactSearchIntent

    data class AddContact(
        val contactId: String,
    ) : ContactSearchIntent

    data class RemoveContact(
        val contactId: String,
    ) : ContactSearchIntent
}

class ContactSearchViewModelMixinImpl(
    initialState: ContactsSearchState = ContactsSearchState(),
    private val remoteRepository: RemoteAddressBookRepository,
) : ContactSearchViewModelMixin {
    override val contactSearchState: StateFlow<ContactsSearchState>
        field = MutableStateFlow(initialState)

    init {
    }

    fun handle(intent: ContactSearchIntent) {
        when (intent) {
            is ContactSearchIntent.AddContact -> {
                contactSearchState.update { current ->
                    current.activeContactIds.let { contactIds ->
                        current.copy(
                            activeContactIds =
                                if (!contactIds.contains(intent.contactId)) {
                                    contactIds + intent.contactId
                                } else {
                                    contactIds
                                },
                        )
                    }
                }
            }

            is ContactSearchIntent.RemoveContact -> {
                contactSearchState.update { current ->
                    current.activeContactIds.let { contactIds ->
                        current.copy(
                            activeContactIds = contactIds.filter { id -> id != intent.contactId },
                        )
                    }
                }
            }

            is ContactSearchIntent.QueryChange -> {
                contactSearchState.update { current ->
                    current.copy(searchQuery = intent.query)
                }
            }

            is ContactSearchIntent.QueryTypeChange -> {
            }
        }
    }

    private suspend fun submitSearch(query: ContactsSearchQueryDto) {
        when (val result = remoteRepository.searchUsers(query)) {
            is RepositoryResponse.Error -> {}

            is RepositoryResponse.Success -> {
            }
        }
    }
}

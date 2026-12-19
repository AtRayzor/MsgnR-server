package dev.timray.messager.screens.contacts

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.components.contacts.ContactsSearchState
import dev.timray.messager.core.contacts.Contact
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.model.toContact
import dev.timray.messager.services.auth.waitForFirstOrNull
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.state.ContactsSearchQueryState
import dev.timray.messager.state.ContactsSearchResultState
import dev.timray.messager.utils.utils.dedupeBy
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.map
import kotlin.collections.plus
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class ContactSearchViewModel(
    private val appStateProvider: AppStateProvider,
    private val remoteRepository: RemoteAddressBookRepository,
    private val localRepository: LocalAddressBookRepository,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : IntentHandlerViewModelBase<ContactsSearchState, ContactSearchIntent>(viewModelScope) {
    private val queryState = MutableStateFlow(ContactsSearchQueryState())

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private val resultsState
        get() =
            queryState
                .debounce(400.milliseconds)
                .flatMapLatest { queryState ->
                    createCombinedSearchResultFlow(queryState = queryState)
                }.map { results -> ContactsSearchResultState.fromResults(results) }
                .distinctUntilChanged()
                .catch { cause ->
                    Log.e(
                        "ContactSearchViewModel",
                        "An exception occurred while updating the remote contact search results.",
                        cause,
                    )
                }

    override val state: StateFlow<ContactsSearchState> =
        combineTransform(queryState, resultsState) { queryState, resultState ->
            emit(
                ContactsSearchState(
                    searchQuery = queryState.searchQuery,
                    queryTypes = queryState.queryTypes,
                    searchResults = resultState.searchResults,
                    activeContactIds = resultState.activeContactIds,
                ),
            )
        }.flowOn(defaultDispatcher)
            .stateIn(
                viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = ContactsSearchState(),
            )

    override fun handle(intent: ContactSearchIntent) {
        when (intent) {
            is ContactSearchIntent.AddContact -> {
                viewModelScope.launch {
                    handleAddContact(intent.contactId)
                }
            }

            is ContactSearchIntent.RemoveContact -> {
                TODO()
            }

            is ContactSearchIntent.QueryChange -> {
                queryState.update { current ->
                    current.copy(searchQuery = intent.query)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun createRemoteSearchQueryResultFlow(queryState: ContactsSearchQueryState) =
        appStateProvider
            .stateFlow
            .flatMapLatest { appState ->
                when (appState) {
                    is AppState.Running
                    if appState.account is AccountState.Onboarded &&
                        appState.connection is ConnectionState.ServerAvailable -> {
                        flow {
                            val dto =
                                ContactsSearchQueryDto(
                                    q = queryState.searchQuery,
                                    types = queryState.queryTypes,
                                )

                            when (val result = remoteRepository.searchUsers(dto)) {
                                is RepositoryResponse.Error -> { }

                                is RepositoryResponse.Success -> {
                                    emit(result.data.map { dto -> dto.toContact() })
                                }
                            }
                        }
                    }

                    else -> {
                        flow { emit(emptyList()) }
                    }
                }
            }

    private fun createCombinedSearchResultFlow(queryState: ContactsSearchQueryState) =
        combineTransform(
            createLocalSearchResultFlow(queryState),
            createRemoteSearchQueryResultFlow(queryState),
        ) { fromLocal, fromRemote ->
            emit((fromLocal + fromRemote).dedupeBy { contact -> contact.resourceId })
        }.buffer(capacity = 1)

    private fun createLocalSearchResultFlow(queryState: ContactsSearchQueryState) =
        localRepository
            .contactsSearchQueryAsFlow(
                q = queryState.searchQuery,
                types = queryState.queryTypes,
            ).map { dtos -> dtos.map { d -> d.toContact() } }
            .buffer(capacity = 1)
            .onStart { emit(emptyList()) }

    private suspend fun handleAddContact(contactId: String) {
        state
            .value
            .searchResults
            .singleOrNull { res -> res.id == contactId }
            ?.also { foundResult ->

                localRepository.addContact(foundResult.toLocalDTO())
            }
    }
}

private fun Contact.toLocalDTO(): LocalCreateContactDto =
    LocalCreateContactDto(
        resourceId = id,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
    )

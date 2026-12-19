package dev.timray.messager.screens.chats.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.core.contacts.Contact
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.toContact
import dev.timray.messager.model.toDTO
import dev.timray.messager.screens.chats.model.NewChatAsyncActions.GoToChatScreen
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.auth.runOnFirst
import dev.timray.messager.services.auth.waitForFirstOrNull
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.state.ContactsSearchQueryState
import dev.timray.messager.state.ContactsSearchResultState
import dev.timray.messager.state.contactsSearchQueryState
import dev.timray.messager.state.setQuery
import dev.timray.messager.utils.toUrlSafeBase64
import dev.timray.messager.utils.utils.discard
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface NewChatAsyncActions {
    data class GoToChatScreen(
        val chatId: String,
    ) : NewChatAsyncActions
}

data class NewChatState(
    val searchQuery: String = "",
    val contacts: List<Contact> = emptyList(),
)

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class NewChatViewModel(
    private val appStateProvider: AppStateProvider,
    private val idsProvider: UserIdsProvider,
    private val remoteRepository: RemoteAddressBookRepository,
    private val localRepository: LocalConversationRepository,
    private val localAddressBookRepository: LocalAddressBookRepository,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
) : ViewModel(viewModelScope = viewModelScope) {
    private val resourceId: String
        get() = idsProvider.getResourceId()

    private val contactsQueryState = MutableStateFlow(contactsSearchQueryState())

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val contactsState: Flow<ContactsSearchResultState>
        get() =
            contactsQueryState
                .flatMapLatest { queryState ->
                    createLocalSearchResultFlow(queryState)
                        .map { contacts -> ContactsSearchResultState(searchResults = contacts) }
                }.debounce(350.milliseconds)
                .onStart { emit(ContactsSearchResultState()) }
                .buffer(capacity = 1)
                .flowOn(defaultDispatcher)

    val state: StateFlow<NewChatState> =
        combineTransform(contactsQueryState, contactsState) { queryState, contactsState ->
            emit(
                NewChatState(
                    searchQuery = queryState.searchQuery,
                    contacts = contactsState.searchResults,
                ),
            )
        }.flowOn(defaultDispatcher)
            .stateIn(viewModelScope, started = SharingStarted.Eagerly, NewChatState())

    private val actionsChannel = Channel<NewChatAsyncActions>(capacity = Channel.UNLIMITED)

    val actionsFlow: Flow<NewChatAsyncActions> =
        actionsChannel
            .receiveAsFlow()

    fun handle(intent: NewChatIntent) {
        when (intent) {
            is NewChatIntent.AddNewChatFromLocal -> {
                viewModelScope.launch { createChatFromLocalContact(intent.contact) }
            }

            is NewChatIntent.AddNewChatFromRemote -> {
                viewModelScope.launch {
                    createChatFromRemoteContact(intent.contact.toDTO())
                }
            }

            is NewChatIntent.SetSearchQuery -> {
                contactsQueryState.update { current -> current.setQuery(intent.q) }
            }
        }
    }

    private suspend fun createChatFromRemoteContact(contact: LocalCreateContactDto) {
        localAddressBookRepository.addContactFromRemote(contact)
        localAddressBookRepository
            .queryContactsAsFlow()
            .mapNotNull { contacts ->
                contacts.firstOrNull { c -> c.resourceId == contact.resourceId }
            }.waitForFirstOrNull()
            ?.also { contact ->
                createChatFromLocalContact(contact)
            }
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun createChatFromLocalContact(contact: LocalContactQueryDto) =
        coroutineScope {
            contact.pairChatId.also { pairChatId ->
                if (pairChatId != null) {
                    viewModelScope.launch {
                        actionsChannel.send(GoToChatScreen(pairChatId))
                    }

                    return@coroutineScope
                }
            }

            val id = Uuid.generateV7().toUrlSafeBase64()

            launch(defaultDispatcher) {
                launch {
                    localRepository.queryAsFlow(id).runOnFirst(
                        onTimeout = { },
                    ) { dto ->
                        actionsChannel.send(GoToChatScreen(dto.id))
                    }
                }

                launch {
                    LocalCreateConversationDto(
                        ownerId = resourceId,
                        userMemberId = resourceId,
                        otherMemberIds = listOf(contact.resourceId),
                    ).let { dto -> localRepository.insertNew(dto) }
                }
            }.discard()
        }

    private fun createLocalSearchResultFlow(queryState: ContactsSearchQueryState) =
        localAddressBookRepository
            .contactsSearchQueryAsFlow(
                q = queryState.searchQuery,
                types = queryState.queryTypes,
            ).map { dtos -> dtos.map { d -> d.toContact() } }
            .buffer(capacity = 1)
            .onStart { emit(emptyList()) }
}

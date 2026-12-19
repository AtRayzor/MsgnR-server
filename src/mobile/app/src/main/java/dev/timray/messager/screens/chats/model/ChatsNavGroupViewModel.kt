package dev.timray.messager.screens.chats.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.ContactSearchViewModelMixin
import dev.timray.messager.model.ContactSearchViewModelMixinImpl
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.NavigationViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.state.PermissionsStateStore
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ChatNavGroupState(
    val contacts: List<LocalContactQueryDto> = emptyList(),
)

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class ChatsNavGroupViewModel(
    appStateProvider: AppStateProvider,
    screenSet: Set<ScreenView<ChatsGroupKey>>,
    navigator: Navigator<ChatsGroupKey>,
    remoteAddressBookRepository: RemoteAddressBookRepository,
    @ViewModelMainCoroutineScope private val scope: CoroutineScope,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val localAddressBookRepository: LocalAddressBookRepository,
    private val localRepository: LocalConversationRepository,
    private val permissionStateStore: PermissionsStateStore,
) : NavigationViewModel<ChatsGroupKey>(
        appStateProvider,
        screenSet,
        navigator,
        viewModelScope,
    ),
    ContactSearchViewModelMixin by ContactSearchViewModelMixinImpl(
        remoteRepository = remoteAddressBookRepository,
    ),
    PermissionsStateStore by permissionStateStore {
    val state: StateFlow<ChatNavGroupState> =
        localAddressBookRepository
            .queryContactsAsFlow()
            .map { contacts ->
                ChatNavGroupState(contacts = contacts)
            }.stateIn(
                viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = ChatNavGroupState(),
            )
}

@Composable
fun ChatsNavGroupViewModel.getContacts(): List<LocalContactQueryDto> {
    val collected by state.collectAsStateWithLifecycle()

    return collected.contacts
}

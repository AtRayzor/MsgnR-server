package dev.timray.messager.screens.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.navigation.AddressBookGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.NavigationViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.model.ActiveChatViewModel
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.Key

data class AddressBookState(
    val contacts: List<LocalContactQueryDto> = emptyList(),
)

@AssistedInject
class AddressBookNavGroupViewModel(
    @Assisted initialDestinationKey: DestinationNavKey<AddressBookGroupKey>?,
    appStateProvider: AppStateProvider,
    screenSet: Set<ScreenView<AddressBookGroupKey>>,
    navigatorFactory: AddressBookGroupNavigator.Factory,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
    private val localRepository: LocalAddressBookRepository,
) : NavigationViewModel<AddressBookGroupKey>(
        appStateProvider,
        screenSet,
        navigatorFactory.create(initialDestinationKey),
        viewModelScope,
    ) {
    val state: StateFlow<AddressBookState>
        field = MutableStateFlow(AddressBookState())

    init {
        viewModelScope.launch(defaultDispatcher) { listenForContacts() }
    }

    private suspend fun listenForContacts() =
        coroutineScope {
            localRepository
                .queryContactsAsFlow()
                .collect { contacts ->
                    state.update { current -> current.copy(contacts = contacts) }
                }
        }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(
        ViewModelScope::class,
        binding = binding<ManualViewModelAssistedFactory>(),
    )
    interface Factory : ManualViewModelAssistedFactory {
        fun create(
            initialDestinationKey: DestinationNavKey<AddressBookGroupKey>?,
        ): AddressBookNavGroupViewModel
    }
}

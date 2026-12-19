package dev.timray.messager.screens.registration.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.model.auth.validatePassword
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.services.remote.data.repositories.RemoteAuthRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
@SingleIn(ViewModelScope::class)
class RegistrationCredentialsViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val repository: RemoteAuthRepository,
    private val clientIdStore: ClientIdStore,
) : IntentHandlerViewModelBase<RegistrationCredentialsState, RegistrationCredentialsIntent>(
        viewModelScope,
    ) {
    override val state: StateFlow<RegistrationCredentialsState>
        field = MutableStateFlow(RegistrationCredentialsState())

    private val actionsChannel =
        Channel<RegistrationCredentialsAction>()

    val actionsFlow: Flow<RegistrationCredentialsAction> =
        actionsChannel
            .receiveAsFlow()
            .distinctUntilChanged()

    override fun handle(intent: RegistrationCredentialsIntent) {
        when (intent) {
            RegistrationCredentialsIntent.GoBack -> {
                viewModelScope.launch {
                    actionsChannel.send(RegistrationCredentialsAction.GoBack)
                }
            }

            is RegistrationCredentialsIntent.Submit -> {
                viewModelScope.launch {
                    submit(intent.email)
                }
            }

            is RegistrationCredentialsIntent.UpdatePassword -> {
                state.update { current ->
                    current.copy(
                        password = intent.password,
                        validation = validatePassword(intent.password, current.repeatedPassword),
                    )
                }
            }

            is RegistrationCredentialsIntent.UpdateRepeatedPassword -> {
                state.update { current ->
                    current.copy(
                        repeatedPassword = intent.repeatedPassword,
                        validation = validatePassword(current.password, intent.repeatedPassword),
                    )
                }
            }
        }
    }

    private suspend fun submit(email: String) {
        val currentState = state.value
        repository
            .register(
                RegistrationRequestDto.CredentialsStage(
                    email = email,
                    password = currentState.password,
                    repeatedPassword = currentState.repeatedPassword,
                    clientId = clientIdStore.clientId,
                ),
            ).also { response ->
                when (response) {
                    is RepositoryResponse.Error<*> -> {}

                    is RepositoryResponse.Success<*> -> {
                        actionsChannel.send(
                            RegistrationCredentialsAction.UpdateCredentials(
                                currentState.password,
                                currentState.repeatedPassword,
                            ),
                        )

                        actionsChannel.send(RegistrationCredentialsAction.GoToNext)
                    }
                }
            }
    }
}

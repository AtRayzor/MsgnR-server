package dev.timray.messager.screens.signin.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.services.remote.data.repositories.RemoteAuthRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
@ViewModelKey
@SingleIn(ViewModelScope::class)
class SignInCredentialsViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val repository: RemoteAuthRepository,
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
) : IntentHandlerViewModelBase<SignInCredentialsState, SignInCredentialsIntent>(viewModelScope) {
    override val state: StateFlow<SignInCredentialsState>
        field = MutableStateFlow(SignInCredentialsState())

    private val asyncActionsChannel =
        Channel<SignInCredentialsAsyncActions>(capacity = Channel.UNLIMITED)

    val asyncActionsFlow: Flow<SignInCredentialsAsyncActions> =
        asyncActionsChannel
            .receiveAsFlow()
            .distinctUntilChanged()

    override fun handle(intent: SignInCredentialsIntent) {
        when (intent) {
            is SignInCredentialsIntent.Submit -> {
                viewModelScope.launch { submit(intent.email) }
            }

            is SignInCredentialsIntent.UpdatePassword -> {
                state.update { current -> current.updatePassword(intent.password) }
            }

            SignInCredentialsIntent.GoBack -> {
                asyncActionsChannel.trySend(SignInCredentialsAsyncActions.GoBack)
            }
        }
    }

    private suspend fun submit(email: String) =
        withContext(dispatcher) {
            val currentPassword = state.value.password
            val dto = SignInRequestDto.CredentialsStage(email = email, password = currentPassword)

            when (val response: RepositoryResponse<SignInResponseDto?> = repository.signIn(dto)) {
                is RepositoryResponse.Error -> {
                    Log.d("SignInCredentialsViewModel", "Password check failed.")
                }

                is RepositoryResponse.Success -> {
                    response.data?.also { data ->
                        asyncActionsChannel.send(SignInCredentialsAsyncActions.PassTokens(data))
                    }
                }
            }
        }
}

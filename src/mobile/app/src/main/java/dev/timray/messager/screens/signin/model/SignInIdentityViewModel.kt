package dev.timray.messager.screens.signin.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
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

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
@SingleIn(ViewModelScope::class)
class SignInIdentityViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val repository: RemoteAuthRepository,
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
) : IntentHandlerViewModelBase<SignInIdentityState, SignInIdentityViewIntent>(viewModelScope) {
    override val state: StateFlow<SignInIdentityState>
        field = MutableStateFlow(SignInIdentityState())

    private val asyncActionsChannel =
        Channel<SignInIdentityAsyncActions>(capacity = Channel.UNLIMITED)

    val asyncActionsFlow: Flow<SignInIdentityAsyncActions> =
        asyncActionsChannel
            .receiveAsFlow()
            .distinctUntilChanged()

    override fun handle(intent: SignInIdentityViewIntent) {
        when (intent) {
            SignInIdentityViewIntent.Submit -> {
                viewModelScope.launch { submit() }
            }

            is SignInIdentityViewIntent.UpdateEmail -> {
                state.update { current -> current.updateEmail(intent.email) }
            }
        }
    }

    private suspend fun submit() =
        withContext(dispatcher) {
            val currentEmail = state.value.email
            val dto = SignInRequestDto.IdentityStage(email = currentEmail)
            Log.d("SignIn-identity", "Submitting email address '$currentEmail'")

            when (val response = repository.signIn(dto)) {
                is RepositoryResponse.Error -> {
                    Log.d("SignIn-identity", "Sign-in was NOT successful.")
                }

                is RepositoryResponse.Success -> {
                    Log.d("SignIn-identity", "Sign-in was successful.")
                    asyncActionsChannel.send(SignInIdentityAsyncActions.UpdateEmail(currentEmail))
                    asyncActionsChannel.send(SignInIdentityAsyncActions.GoToNext)
                }
            }
        }
}

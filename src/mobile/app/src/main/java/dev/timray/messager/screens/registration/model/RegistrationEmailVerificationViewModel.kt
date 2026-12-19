package dev.timray.messager.screens.registration.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.screens.verification.EmailVerificationScreenStatus
import dev.timray.messager.services.state.AccountEvent
import dev.timray.messager.services.state.AppEventSource
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

data class EmailVerificationState(
    val status: EmailVerificationScreenStatus = EmailVerificationScreenStatus.INCOMPLETE,
)

sealed interface RegistrationEmailVerificationAsyncActions {
    object GoToNext : RegistrationEmailVerificationAsyncActions
}

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class RegistrationEmailVerificationScreenViewModel(
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    private val eventSource: AppEventSource,
) : ViewModel() {
    val state: StateFlow<EmailVerificationState>
        field = MutableStateFlow(EmailVerificationState())

    val asyncActionChannel: ReceiveChannel<RegistrationEmailVerificationAsyncActions>
        field = Channel(capacity = Channel.UNLIMITED)

    val appEventFlow =
        eventSource
            .subscribe(EventSubscriptionKey)
            .distinctUntilChanged()
            .filterIsInstance<AccountEvent.NewUserEmailConfirmationEvent>()

    init {
        viewModelScope.launch(dispatcher) {
            appEventFlow.collect { event ->

                when (event) {
                    AccountEvent.NewUserEmailConfirmationFailed -> {
                        state.update { current -> current.copy(status = EmailVerificationScreenStatus.FAILURE) }
                    }

                    AccountEvent.NewUserEmailConfirmed -> {
                        state.update { current -> current.copy(status = EmailVerificationScreenStatus.SUCCESS) }
                        delay(5.seconds)
                        asyncActionChannel.send(RegistrationEmailVerificationAsyncActions.GoToNext)
                    }
                }
            }
        }
    }

    object EventSubscriptionKey

    override fun onCleared() {
        eventSource.unsubscribe(EventSubscriptionKey)
    }
}

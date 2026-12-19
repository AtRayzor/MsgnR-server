package dev.timray.messager.screens.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.services.remote.data.dtos.notification.AccountVerificationNotificationDto
import dev.timray.messager.services.remote.network.notification.NotificationSource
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

enum class EmailVerificationScreenStatus {
    INCOMPLETE,
    SUCCESS,
    FAILURE,
}

data class EmailVerificationState(
    val status: EmailVerificationScreenStatus = EmailVerificationScreenStatus.INCOMPLETE,
)

sealed interface EmailVerificationAsyncActions {
    object Return : EmailVerificationAsyncActions
}

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class EmailVerificationScreenViewModel(
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    private val notificationSource: NotificationSource,
) : ViewModel() {
    val state: StateFlow<EmailVerificationState>
        field = MutableStateFlow(EmailVerificationState())

    val asyncActionChannel: ReceiveChannel<EmailVerificationAsyncActions>
        field = Channel(capacity = Channel.UNLIMITED)

    val notificationFlow =
        notificationSource
            .subscribe(NOTIFICATION_KEY)
            .distinctUntilChanged()
            .filterIsInstance<AccountVerificationNotificationDto>()

    init {
        viewModelScope.launch(dispatcher) {
            notificationFlow.collect { notification ->

                when {
                    notification.successful -> {
                        state.update { current -> current.copy(status = EmailVerificationScreenStatus.SUCCESS) }
                        delay(5.seconds)
                        asyncActionChannel.send(EmailVerificationAsyncActions.Return)
                    }

                    else -> {
                        state.update { current -> current.copy(status = EmailVerificationScreenStatus.FAILURE) }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        notificationSource.unsubscribe(NOTIFICATION_KEY)
    }

    private companion object {
        const val NOTIFICATION_KEY = "EMAIL_VERIFICATION_VIEW_MODEL"
    }
}

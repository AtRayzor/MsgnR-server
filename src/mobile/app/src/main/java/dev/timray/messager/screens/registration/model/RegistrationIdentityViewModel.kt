package dev.timray.messager.screens.registration.model

import androidx.lifecycle.ViewModel
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto.IdentityStage
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.services.remote.data.repositories.NetworkError
import dev.timray.messager.services.remote.data.repositories.RemoteAuthRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryError
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

@Inject
@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class RegistrationIdentityViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val repository: RemoteAuthRepository,
    private val clientIdStore: ClientIdStore,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : IntentHandlerViewModelBase<RegistrationIdentityState, RegistrationIdentityIntent>(
        viewModelScope,
    ) {
    private val input = MutableStateFlow("")

    @OptIn(FlowPreview::class)
    private val errorFlow: Flow<String?> =
        input
            .debounce(300.milliseconds)
            .map { email -> validateEmailAddress(email) }
            .distinctUntilChanged()

    private val uncheckAddressIdentityStateFlow =
        combineTransform(input, errorFlow) { email, error ->
            emit(
                RegistrationIdentityState(
                    email = email,
                    emailError = error,
                ),
            )
        }.distinctUntilChanged()
            .onStart { emit(registrationIdentityState(input.value)) }

    @OptIn(FlowPreview::class)
    private val remoteCheckErrorFlow: Flow<String?> =
        uncheckAddressIdentityStateFlow
            .debounce { identityState ->
                if (identityState.emailError == null) {
                    200.milliseconds
                } else {
                    0.milliseconds
                }
            }.map { uncheckAddressState ->
                if (uncheckAddressState.emailError == null) {
                    submitEmail(uncheckAddressState)
                } else {
                    null
                }
            }.onStart { emit(null) }

    override val state: StateFlow<RegistrationIdentityState> =
        combineTransform(
            uncheckAddressIdentityStateFlow,
            remoteCheckErrorFlow,
        ) { uncheckedState, remoteError ->
            if (remoteError == null) {
                emit(uncheckedState)
            } else {
                uncheckedState
                    .copy(emailError = uncheckedState.emailError ?: remoteError)
                    .also { checkedAddressState ->
                        emit(checkedAddressState)
                    }
            }
        }.flowOn(defaultDispatcher)
            .stateIn(
                viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = RegistrationIdentityState(),
            )

    private val actionChannel = Channel<RegistrationIdentityActions>(capacity = Channel.UNLIMITED)

    val actionsFlow: Flow<RegistrationIdentityActions> =
        actionChannel
            .receiveAsFlow()
            .distinctUntilChanged()

    override fun handle(intent: RegistrationIdentityIntent) {
        when (intent) {
            RegistrationIdentityIntent.ContinueToNext -> {
                actionChannel.trySend(RegistrationIdentityActions.UpdateEmail(state.value.email))
                actionChannel.trySend(RegistrationIdentityActions.GoToNext)
            }

            is RegistrationIdentityIntent.UpdateEmail -> {
                input.update { intent.email }
            }
        }
    }

    private suspend fun submitEmail(currentState: RegistrationIdentityState): String? =
        when (
            val response =
                repository.register(
                    IdentityStage(
                        clientId = clientIdStore.clientId,
                        email = currentState.email,
                    ),
                )
        ) {
            is RepositoryResponse.Error -> {
                mapEmailErrors(response.error)
            }

            is RepositoryResponse.Success -> {
                null
            }
        }
}

private const val EMAIL_ADDRESS_ALREADY_IN_USE_ERROR =
    "An account already exists with the provided email address."

private const val EMAIL_CHECK_FAILED_ERROR =
    "The provided email address could not be checked.  " +
        "This is all on us.  If the issue persists, please contact support."

private const val EMAIL_REQUIRED_MESSAGE = "Email address is required."

private const val INVALID_EMAIL_MESSAGE = "Invalid email address."

private val emailValidationRegex =
    Regex(
        "^(?:(?<local>(?:[\\w!#$%&'*+/=?^_`{|}~\\p{L}\\p{N}-.]+" +
            "|\"[^\"]+\"))+" +
            "(?<!.{64})@(?<domain>(?:[\\w\\p{L}\\p{N}-]+\\.[A-Za-z\\p{L}]{2,})" +
            "|(?:0|1\\d{0,2}|2[0-4]\\d|25[0-5])" +
            "(?:.(?:0|1\\d{0,2}|2[0-4]\\d|25[0,5])){3}" +
            "(?::\\d)?)(?<!.{255}))(?<!.{320})$",
    )

private fun validateEmailAddress(value: String): String? =
    when {
        value.isEmpty() -> EMAIL_REQUIRED_MESSAGE
        !emailValidationRegex.matches(value) -> INVALID_EMAIL_MESSAGE
        else -> null
    }

private fun mapEmailErrors(repoError: RepositoryError) =
    when (repoError) {
        is NetworkError.HttpError if repoError.code == 400 -> {
            EMAIL_ADDRESS_ALREADY_IN_USE_ERROR
        }

        is NetworkError.HttpError if repoError.code == 500 -> {
            EMAIL_CHECK_FAILED_ERROR
        }

        else -> {
            null
        }
    }

private fun registrationIdentityState(email: String = ""): RegistrationIdentityState =
    RegistrationIdentityState(email = email, emailError = validateEmailAddress(email))

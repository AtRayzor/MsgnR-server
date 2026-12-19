package dev.timray.messager.screens.registration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.model.auth.RegistrationGroupScreenViewModel
import dev.timray.messager.model.auth.getCurrentEmail
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.auth.registration.RegistrationContentLayout
import dev.timray.messager.screens.registration.model.RegistrationEmailVerificationAsyncActions
import dev.timray.messager.screens.registration.model.RegistrationEmailVerificationScreenViewModel
import dev.timray.messager.screens.verification.EmailVerificationScreenStatus
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<RegistrationGroupKey>>())
class RegistrationEmailVerificationView : ScreenView<RegistrationGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<RegistrationGroupKey>>.() -> Unit = {
        entry(RegistrationScreensKey.EmailVerification) { key ->
            val viewModel = localViewModel<RegistrationGroupKey, RegistrationEmailVerificationScreenViewModel>(key)
            val groupViewModel = sharedViewModel<RegistrationGroupScreenViewModel>(key.groupKey)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val navigator = getSharedNavigator(key.groupKey)
            val currentEmail = groupViewModel.getCurrentEmail()

            RegistrationContentLayout("Confirm Email") {
                when (state.status) {
                    EmailVerificationScreenStatus.INCOMPLETE -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("An a confirmation email has been sent to $currentEmail.")
                        }
                    }

                    EmailVerificationScreenStatus.SUCCESS -> {
                        Text("Your account has been confirmed")
                    }

                    EmailVerificationScreenStatus.FAILURE -> {
                        Text("Your account could not be confirmed.")
                    }
                }
            }

            LaunchedEffect(Unit) {
                viewModel.asyncActionChannel.consumeEach { action ->
                    when (action) {
                        RegistrationEmailVerificationAsyncActions.GoToNext -> {
                            navigator.navigate(RegistrationScreensKey.NotificationStageKey)
                        }
                    }
                }
            }
        }
    }
}

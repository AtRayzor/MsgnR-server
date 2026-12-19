package dev.timray.messager.screens.verification

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.layout.AuthContentLayout
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.EmailVerificationScreenKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class EmailVerificationScreenView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry<EmailVerificationScreenKey> { key ->
            val viewModel = localViewModel<AppGroupKey, EmailVerificationScreenViewModel>(key)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val navigator = getSharedNavigator(AppGroupKey)

            AuthContentLayout("Confirm Email") {
                when (state.status) {
                    EmailVerificationScreenStatus.INCOMPLETE -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("An a confirmation email has been sent to ${key.email}.")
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
                        EmailVerificationAsyncActions.Return -> {
                            navigator.pop()
                        }
                    }
                }
            }
        }
    }
}

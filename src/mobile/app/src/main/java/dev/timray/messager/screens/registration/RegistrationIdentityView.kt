package dev.timray.messager.screens.registration

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.model.auth.RegistrationGroupScreenViewModel
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.navigation.getLocalNavigatorFor
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.auth.registration.RegistrationContentLayout
import dev.timray.messager.screens.registration.model.RegistrationGroupIntent
import dev.timray.messager.screens.registration.model.RegistrationIdentityActions
import dev.timray.messager.screens.registration.model.RegistrationIdentityIntent
import dev.timray.messager.screens.registration.model.RegistrationIdentityViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<RegistrationGroupKey>>())
class RegistrationIdentityView : RegistrationGroupScreenView {
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<RegistrationGroupKey>>.() -> Unit = {
            entry(RegistrationScreensKey.IdentityStageKey) { key ->
                val groupViewModel = sharedViewModel<RegistrationGroupScreenViewModel>(key.groupKey)
                val viewModel =
                    localViewModel<RegistrationGroupKey, RegistrationIdentityViewModel>(key)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val navigator = getLocalNavigatorFor(key)

                RegistrationContentLayout(
                    subtitle = "Identity",
                    actions = {
                        Button(
                            enabled = !state.hasEmailError,
                            onClick = {
                                viewModel.handle(
                                    RegistrationIdentityIntent.ContinueToNext,
                                )
                            },
                        ) {
                            Text("Next")
                        }
                    },
                ) {
                    EmailTextField(
                        value = state.email,
                        label = "Email",
                        isError = state.hasEmailError,
                        errorText = state.emailError,
                        onChange = { value ->
                            viewModel.handle(RegistrationIdentityIntent.UpdateEmail(value))
                        },
                        onNext = {
                            viewModel.handle(RegistrationIdentityIntent.ContinueToNext)
                        },
                        enableNextAction = !state.hasEmailError,
                    )
                }

                LaunchedEffect(Unit) {
                    if (state.email.isEmpty()) {
                        viewModel.handle(RegistrationIdentityIntent.UpdateEmail(""))
                    }

                    viewModel.actionsFlow.collect { action ->
                        when (action) {
                            RegistrationIdentityActions.GoToNext -> {
                                navigator.navigate(RegistrationScreensKey.CredentialsStageKey)
                            }

                            is RegistrationIdentityActions.UpdateEmail -> {
                                groupViewModel.handle(
                                    RegistrationGroupIntent.UpdateEmail(action.email),
                                )
                            }
                        }
                    }
                }
            }
        }
}

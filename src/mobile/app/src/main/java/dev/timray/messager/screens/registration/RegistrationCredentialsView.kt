package dev.timray.messager.screens.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.model.auth.PasswordMatchState
import dev.timray.messager.model.auth.RegistrationGroupScreenViewModel
import dev.timray.messager.model.auth.getCurrentEmail
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.navigation.getLocalNavigatorFor
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.auth.registration.PasswordValidationDisplay
import dev.timray.messager.screens.auth.registration.RegistrationContentLayout
import dev.timray.messager.screens.registration.model.RegistrationCredentialsAction
import dev.timray.messager.screens.registration.model.RegistrationCredentialsIntent
import dev.timray.messager.screens.registration.model.RegistrationCredentialsViewModel
import dev.timray.messager.screens.registration.model.RegistrationGroupIntent.UpdateCredentials
import dev.timray.messager.screens.registration.model.getPasswordError
import dev.timray.messager.screens.registration.model.isValid
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<RegistrationGroupKey>>())
class RegistrationCredentialsView : RegistrationGroupScreenView {
    override val entryProvider:
        EntryProviderScope<DestinationNavKey<RegistrationGroupKey>>.() -> Unit = {
            entry(RegistrationScreensKey.CredentialsStageKey) { key ->
                val groupViewModel = sharedViewModel<RegistrationGroupScreenViewModel>(key.groupKey)
                val viewModel =
                    localViewModel<RegistrationGroupKey, RegistrationCredentialsViewModel>(key)
                val state by viewModel.state.collectAsStateWithLifecycle()
                val navigator = getLocalNavigatorFor(key)
                val appNavigator = getSharedNavigator(AppGroupKey)
                val currentEmail = groupViewModel.getCurrentEmail()

                RegistrationContentLayout(
                    subtitle = "Password",
                    actions = {
                        Button(
                            onClick = { viewModel.handle(RegistrationCredentialsIntent.GoBack) },
                        ) {
                            Text("Back")
                        }
                        FilledTonalButton(
                            enabled = state.isValid,
                            onClick = {
                                viewModel.handle(
                                    RegistrationCredentialsIntent.Submit(currentEmail),
                                )
                            },
                        ) {
                            Text("Submit")
                        }
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PasswordTextField(
                                label = "Password",
                                value = state.password,
                                onChange = { value ->
                                    viewModel.handle(
                                        RegistrationCredentialsIntent.UpdatePassword(
                                            value,
                                        ),
                                    )
                                },
                                isError = state.hasPasswordError,
                                errorText = state.getPasswordError(),
                            )

                            PasswordTextField(
                                label = "Repeat password",
                                value = state.repeatedPassword,
                                onChange = { value ->
                                    viewModel.handle(
                                        RegistrationCredentialsIntent.UpdateRepeatedPassword(
                                            value,
                                        ),
                                    )
                                },
                                isError =
                                    state.passwordMatchStatus == PasswordMatchState.DOES_NOT_MATCH,
                                enableDoneAction = state.isValid,
                                onDone = {
                                    viewModel.handle(
                                        RegistrationCredentialsIntent.Submit(currentEmail),
                                    )
                                },
                            )
                        }

                        PasswordValidationDisplay(state.validation)
                    }

                    LaunchedEffect(Unit) {
                        viewModel.actionsFlow.collect { action ->
                            when (action) {
                                RegistrationCredentialsAction.GoBack -> {
                                    navigator.navigateOrPopTo(
                                        RegistrationScreensKey.IdentityStageKey,
                                    )
                                }

                                RegistrationCredentialsAction.GoToNext -> {
                                    navigator.navigate(RegistrationScreensKey.EmailVerification)
                                }

                                is RegistrationCredentialsAction.UpdateCredentials -> {
                                    groupViewModel.handle(
                                        UpdateCredentials(action.password, action.repeatedPassword),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
}

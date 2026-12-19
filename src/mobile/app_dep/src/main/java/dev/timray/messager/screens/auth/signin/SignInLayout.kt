package dev.timray.messager.screens.auth.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.core.accounts.SignInStage
import dev.timray.messager.model.auth.SignInScreenViewModel
import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.screens.auth.AuthLayout
import dev.timray.messager.utils.NotificationSeverity

@Composable
fun SignInLayout(
    stage: SignInStage,
    content: @Composable () -> Unit
) {

    val navigator = LocalNavigator.currentOrThrow
    val viewModel = hiltViewModel<SignInScreenViewModel, SignInScreenViewModel.Factory> { factory ->
        factory.create()
    }
    val errorState = viewModel.rememberErrorState()

    LaunchedEffect(errorState.errorMessage) {
        errorState.errorMessage ?: return@LaunchedEffect
        navigator.navigate {
            updateStack {
                it.push(
                    CommonNavDestinationKey.Notification(
                        severity = NotificationSeverity.ERROR,
                        headline = "Sign in failed",
                        supportingText = errorState.errorMessage,
                    )
                )
            }
        }
    }

    AuthLayout(
        title = "Sign in",
        subtitle = stage.name,
        errorFlowSource = { viewModel.errorFlow },
        onErrorDismissed = { viewModel.clearError() },
        actions = {
            when (stage) {
                SignInStage.Identity -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        TextButton(onClick = {
                            viewModel.navigator.navigate {
                                updateStack {
                                    it.push(
                                        RegistrationNavDestinationKey.Identity
                                    )
                                }
                            }
                        }) {
                            Text("Register")
                        }
                        Button(
                            enabled = !errorState.hasEmailFieldError,
                            onClick = {
                                viewModel.submit()
                            }
                        ) {
                            Text("Continue")
                        }
                    }
                }

                SignInStage.Password -> {
                    FilledTonalButton(onClick = {
                        viewModel.navigator.navigate {
                            updateStack {
                                it.dropLast()
                            }
                        }
                    }) {
                        Text("Back")
                    }

                    Button(
                        enabled = !errorState.hasPasswordFieldError,
                        onClick = {
                            viewModel.submit()
                        }
                    ) {
                        Text("Submit")
                    }
                }
            }
        },
    ) {
        content()
    }
}
package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.core.accounts.RegistrationStage
import dev.timray.messager.model.auth.RegistrationScreenViewModel
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.screens.auth.AuthLayout

@Composable
fun RegistrationLayout(
    key: RegistrationNavDestinationKey,
    content: @Composable () -> Unit
) {
    val stage = key.stage
    val viewModel = hiltViewModel<
            RegistrationScreenViewModel,
            RegistrationScreenViewModel.Factory
            > { factory -> factory.create(key.group) }
    val errorState = viewModel.rememberErrorState()

    AuthLayout(
        title = "Registration",
        subtitle = stage.name,
        errorFlowSource = { viewModel.errorNotificationFlow },
        onErrorDismissed = { viewModel.clearError() },
        actions = {
            when (stage) {
                RegistrationStage.Identity -> {
                    Button(
                        enabled = !errorState.hasEmailFieldError,
                        onClick = {
                            viewModel.submit()
                        }
                    ) {
                        Text("Continue")
                    }
                }

                RegistrationStage.Password -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = {
                                viewModel.navigator.navigate { updateStack { it.dropLast() } }
                            }
                        ) { Text("Back") }
                        Button(
                            enabled = !errorState.hasPasswordError,
                            onClick = {
                                viewModel.submit()
                            }
                        ) { Text("Submit") }
                    }
                }

                else -> {}

            }
        }) {
        content()
    }
}

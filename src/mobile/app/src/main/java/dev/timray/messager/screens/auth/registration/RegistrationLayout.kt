package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.model.auth.RegistrationScreenViewModel

@Composable
fun RegistrationLayout(
    stage: RegistrationStage,
    content: @Composable () -> Unit
) {
    val viewModel = hiltViewModel<RegistrationScreenViewModel>()

    AuthLayout(title = "Registration", subtitle = stage.name, actions = {
        when (stage) {
            RegistrationStage.Identity -> {
                Button(onClick = {
                    viewModel.submit()
                }) {
                    Text("Continue")
                }
            }

            RegistrationStage.Password -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = {
                        viewModel.navigator.navigate { updateStack { pop() } }
                    }) { Text("Back") }
                    Button(onClick = {
                        viewModel.submit()
                    }) { Text("Submit") }
                }
            }

            else -> {}

        }
    }) {
        content()
    }
}

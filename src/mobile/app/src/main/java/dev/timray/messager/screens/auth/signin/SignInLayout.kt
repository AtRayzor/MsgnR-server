package dev.timray.messager.screens.auth.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.domains.accounts.SignInStage
import dev.timray.messager.model.auth.SignInScreenViewModel
import dev.timray.messager.navigation.SignInBackStackKey

@Composable
fun SignInLayout(
    stage: SignInStage,
    content: @Composable () -> Unit
) {
    val viewModel = hiltViewModel<SignInScreenViewModel>()

    AuthLayout(title = "Sign in", subtitle = stage.name, actions = {
        when (stage) {
            SignInStage.Identity -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    TextButton(onClick = {
                        viewModel.navigator
                    }) {
                        Text("Register")
                    }
                    Button(onClick = {
                        viewModel.submit()
                    }) {
                        Text("Continue")
                    }
                }
            }

            SignInStage.Password -> {
                FilledTonalButton(onClick = {
                    viewModel.navigator.navigate {
                        updateStack(SignInBackStackKey) {
                            pop()
                        }
                    }
                }) {
                    Text("Back")
                }

                Button(onClick = {
                    viewModel.submit()
                }) {
                    Text("Submit")
                }
            }
        }
    }) {
        content()
    }
}
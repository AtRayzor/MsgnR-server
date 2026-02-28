package dev.timray.messager.screens.sections

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.app.MainViewModel
import dev.timray.messager.navigation.BackStackKey
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination
import dev.timray.messager.screens.auth.AuthScreen

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.welcomeScreen() {
    val mainViewModel: MainViewModel = hiltViewModel()
    val navigator = mainViewModel.navigator

    entry<PublicNavDestination.Welcome> {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Welcome to MessageR", style = MaterialTheme.typography.headlineLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    navigator.navigate {
                        updateStack(RegistrationBackStackKey) {
                            push(RegistrationNavDestination.Identity)
                        }
                    }
                }) {
                    Text(text = "Register")
                }
                Button(onClick = {
                    navigator.navigate {
                        updateStack(SignInBackStackKey) {
                            updateStack(SignInBackStackKey) {
                                push(SignInNavDestination.Identity)
                            }
                        }
                    }
                }) {
                    Text(text = "Sign in")
                }
            }
        }
    }
}

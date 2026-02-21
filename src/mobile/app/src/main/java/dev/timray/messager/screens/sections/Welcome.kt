package dev.timray.messager.screens.sections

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
import dev.timray.messager.MainViewModel
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.Screen
import dev.timray.messager.screens.auth.AuthScreen

@Composable
fun Screen.Welcome.Content() {
    val mainViewModel: MainViewModel = hiltViewModel()
    val navigator = mainViewModel.navigator

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp), horizontalAlignment = Alignment.CenterHorizontally)  {
        Text(text = "Welcome to MessageR", style = MaterialTheme.typography.headlineLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                navigator.navigate(BackstackAction.Push(Screen.Auth(AuthScreen.Register())))
            }) {
                Text(text = "Register")
            }
            Button(onClick = {
                navigator.navigate(BackstackAction.Push(Screen.Auth(AuthScreen.SignIn())))
            }) {
                Text(text = "Sign in")
            }
        }
    }
}

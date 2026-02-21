package dev.timray.messager.screens.sections

import androidx.compose.runtime.Composable
import dev.timray.messager.navigation.Screen
import dev.timray.messager.screens.auth.AuthScreen
import dev.timray.messager.screens.auth.registration.Content
import dev.timray.messager.screens.auth.signin.Content

@Composable
fun Screen.Auth.Content(){
    when(screen){
        AuthScreen.CreateProfile -> TODO()
        AuthScreen.PasswordReset -> TODO()
        is AuthScreen.Register -> screen.Content()
        is AuthScreen.SignIn -> screen.Content()
    }
}
package dev.timray.messager.screens.auth

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.domains.accounts.SignInStage
import kotlinx.serialization.Serializable

sealed class AuthScreen : NavKey {
    @Serializable
    data class SignIn(val stage: SignInStage = SignInStage.Identity) : AuthScreen()

    @Serializable
    data class Register(val stage: RegistrationStage = RegistrationStage.Identity) : AuthScreen()

    @Serializable
    object CreateProfile : AuthScreen()

    @Serializable
    object PasswordReset : AuthScreen()
}
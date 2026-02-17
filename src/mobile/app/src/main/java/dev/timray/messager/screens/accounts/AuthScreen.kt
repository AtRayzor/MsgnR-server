package dev.timray.messager.screens.accounts

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.domains.accounts.AuthStage
import kotlinx.serialization.Serializable

sealed interface AuthScreen : NavKey {
    @Serializable
    data class SignIn(val stage: AuthStage) : AuthScreen

    @Serializable
    data class Register(val stage: AuthStage) : AuthScreen

    @Serializable
    object CreateProfile : AuthScreen

    @Serializable
    object PasswordReset : AuthScreen
}
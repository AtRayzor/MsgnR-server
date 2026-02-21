package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.screens.auth.AuthScreen
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {
    @Serializable
    object Welcome : Screen

    @Serializable
    data class Auth(val screen: AuthScreen) : Screen

    @Serializable
    object App : Screen

    sealed class Account : Screen {
        @Serializable
        object Onboarding : Account()

        @Serializable
        object AccountSuspended : Account()

        @Serializable
        object AccountVerification : Account()
    }
}
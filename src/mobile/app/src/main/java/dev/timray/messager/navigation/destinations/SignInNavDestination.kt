package dev.timray.messager.navigation.destinations

import dev.timray.messager.domains.accounts.SignInStage
import kotlinx.serialization.Serializable

sealed class SignInNavDestination(val stage: SignInStage) : NavDestination  {
    @Serializable
    object Identity : SignInNavDestination(SignInStage.Identity)

    @Serializable
    object Password : SignInNavDestination(SignInStage.Password)

    companion object {
        fun factory(stage: SignInStage) =
            when (stage) {
                SignInStage.Identity -> Identity
                SignInStage.Password -> Password
            }
    }
}
package dev.timray.messager.navigation.destinations

import dev.timray.messager.domains.accounts.RegistrationStage
import kotlinx.serialization.Serializable

sealed class RegistrationNavDestination(val stage: RegistrationStage) : NavDestination {
    @Serializable
    object Identity : RegistrationNavDestination(RegistrationStage.Identity)

    @Serializable
    object Password : RegistrationNavDestination(RegistrationStage.Password)

    @Serializable
    object Verification : RegistrationNavDestination(RegistrationStage.Verification)

    @Serializable
    object Notification : RegistrationNavDestination(RegistrationStage.Notification)

    companion object {
        fun factory(stage: RegistrationStage) =
            when (stage) {
                RegistrationStage.Identity -> Identity
                RegistrationStage.Password -> Password
                RegistrationStage.Verification -> Verification
                RegistrationStage.Notification -> Notification
            }
    }
}
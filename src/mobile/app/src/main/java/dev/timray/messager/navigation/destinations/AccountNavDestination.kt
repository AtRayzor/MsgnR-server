package dev.timray.messager.navigation.destinations

import kotlinx.serialization.Serializable

sealed interface AccountNavDestination : NavDestination {
    @Serializable
    object OnboardingNavDestination : AccountNavDestination

    @Serializable
    object AccountSuspendedNavDestination : AccountNavDestination

    @Serializable
    object AccountVerificationNavDestination : AccountNavDestination
}

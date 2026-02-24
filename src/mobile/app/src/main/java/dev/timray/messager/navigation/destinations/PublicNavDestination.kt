package dev.timray.messager.navigation.destinations

import kotlinx.serialization.Serializable

sealed interface PublicNavDestination : NavDestination {
    @Serializable
    object Welcome : PublicNavDestination
}


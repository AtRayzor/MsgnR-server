package dev.timray.messager.navigation.destinations

import kotlinx.serialization.Serializable

sealed interface CommonNavDestination : NavDestination {
    @Serializable
    object Loading : CommonNavDestination

    @Serializable
    data class Error(val message: String) : CommonNavDestination
}
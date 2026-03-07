package dev.timray.messager.navigation.destinations

import kotlinx.serialization.Serializable

sealed interface AppNavDestination : NavDestination {
    @Serializable
    data class ChatList(val userResourceId: String) : AppNavDestination

    @Serializable
    data class ActiveChat(val id: String? = null, val targetId: String? = null) : AppNavDestination

    @Serializable
    object NewChat : AppNavDestination

    @Serializable
    object NewGroupChat : AppNavDestination

    @Serializable
    object Menu : AppNavDestination

}
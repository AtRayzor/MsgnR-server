package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.CommonNavDestination
import dev.timray.messager.navigation.destinations.PublicNavDestination


data class NavigationState(
    val currentLocation: Location<NavKey, BackStackKey<NavKey>> = Location(
        backStackKey = CommonBackStackKey,
        destination = CommonNavDestination.Loading,
    ),
    val activeBackStack: List<NavKey> = listOf(CommonNavDestination.Loading),
    val backStackKeyChanged: Boolean = false
)


data class InternalNavigationState(
    var startLocation: Location<NavKey, BackStackKey<NavKey>> = Location(
        PublicBackStackKey,
        PublicNavDestination.Welcome
    ),
    var backStackMap: Map<BackStackKey<NavKey>, List<NavKey>> = mutableMapOf(
        CommonBackStackKey to listOf(CommonNavDestination.Loading)
    ),
    var backStackKeyStack: List<BackStackKey<NavKey>> = listOf(CommonBackStackKey),
    var disallowedBackStackKeys: List<BackStackKey<NavKey>> = listOf(),
    var backStackKeyChanged: Boolean = false
) {
    val isEmpty
        get() =
            backStackKeyStack.isEmpty()
                    || backStackMap.isEmpty()
                    || backStackMap.all { k -> k.value.isEmpty() }
    val activeBackStackKey
        get() = backStackKeyStack.lastOrNull()
            ?: error("At least one active back stack is required.")
    val activeBackStack
        get() = backStackMap[activeBackStackKey]
            ?: error("No backstack was found for the given key.")
    val activeDestination
        get() = activeBackStack.lastOrNull()
            ?: error("The active back stack is required to contain one or more items.")

    fun toState() =
        NavigationState(
            currentLocation = Location(
                backStackKey = activeBackStackKey,
                destination = activeDestination
            ),
            activeBackStack = activeBackStack,
            backStackKeyChanged = backStackKeyChanged
        )
}



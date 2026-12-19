package dev.timray.messager.navigation

import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey

data class NavigationState(
    val backStack: List<BaseNavDestinationKey>,
    val startNavDestinationKey: BaseNavDestinationKey,
    val activeKey: BaseNavDestinationKey,
    val activeGroupKey: NavEntryGroupKey,
    val removedKeys: List<BaseNavDestinationKey> = emptyList(),
    val removedGroups: List<NavEntryGroupKey> = emptyList(),
    val forbiddenGroups: List<NavEntryGroupKey> = emptyList(),
)

fun NavigationState.getLocation(): Location<NavEntryGroupKey, BaseNavDestinationKey> =
    Location(groupKey = activeGroupKey, destinationKey = activeKey)

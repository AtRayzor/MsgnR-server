package dev.timray.messager.navigation

import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.NavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey
import dev.timray.messager.navigation.keys.SecureNavEntryGroup

fun <G : NavEntryGroupKey> initialAppNavState(startKey: NavDestinationKey<G>) =
    NavigationState(
        forbiddenGroups = listOf(SecureNavEntryGroup),
        startNavDestinationKey = CommonNavDestinationKey.Loading,
        backStack = listOf(startKey),
        activeKey = startKey,
        activeGroupKey = startKey.group,
        removedKeys = emptyList(),
        removedGroups = emptyList(),
    )

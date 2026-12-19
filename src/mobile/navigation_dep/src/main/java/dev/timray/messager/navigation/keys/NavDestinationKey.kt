package dev.timray.messager.navigation.keys

import androidx.navigation3.runtime.NavKey

interface BaseNavDestinationKey :
    NavKey,
    ViewModelScopeKey {
    val group: NavEntryGroupKey
}

sealed class NavDestinationKey<out G : NavEntryGroupKey>(
    open override val group: G,
) : BaseNavDestinationKey

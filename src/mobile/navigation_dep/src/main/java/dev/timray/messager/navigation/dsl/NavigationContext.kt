package dev.timray.messager.navigation.dsl

import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.PublicNavEntryGroup
import dev.timray.messager.navigation.keys.SecureNavEntryGroup

class NavigationScope {
    private val state: NavigationState
    var updatedBackstack: List<BaseNavDestinationKey> = listOf()
        private set

    internal constructor(state: NavigationState) {
        this@NavigationScope.state = state
    }

    fun removeForbiddenGroups() = updateStack { backstack -> backstack.filter { it.group !in state.forbiddenGroups } }

    fun resetToStart() = updateStack { listOf(state.startNavDestinationKey) }

    fun removePublicGroup() = updateStack { it.filterNotInGroup(PublicNavEntryGroup) }

    fun removeSecureGroup() = updateStack { it.filterNotInGroup(SecureNavEntryGroup) }

    fun updateStack(updater: UpdateBackStackScope.(List<BaseNavDestinationKey>) -> List<BaseNavDestinationKey>) {
        updatedBackstack =
            state.backStack.let {
                UpdateBackStackScope.run { updater(it) }
            }
    }
}

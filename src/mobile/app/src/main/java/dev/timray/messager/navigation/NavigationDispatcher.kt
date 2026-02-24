package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavBackStack
import dev.timray.messager.navigation.destinations.NavDestination
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class NavigationDispatcher @Inject constructor() {
    private val _listeners: MutableList<(NavDestination?, backstack: List<NavDestination>?) -> Unit> =
        mutableListOf()

    fun  dispatch(action: () -> List<NavDestination>?) {
        val backstack = action()
        val current = backstack?.lastOrNull()
        notifyListeners(current, backstack)
    }

    fun subscribe(callback: (NavDestination?, List<NavDestination>?) -> Unit) {
        _listeners.add(callback)
    }

    fun unsubscribe(callback: (NavDestination?, NavBackStack<NavDestination>?) -> Unit) {
        _listeners.remove(callback)
    }

    private fun notifyListeners(current: NavDestination?, backstack: List<NavDestination>?) {
        _listeners.forEach { callback ->
            callback(current, backstack)
        }
    }
}
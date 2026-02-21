package dev.timray.messager.navigation

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainNavigator @Inject constructor() {
    private val _listeners: MutableList<(Screen, backstack: List<Screen>) -> Unit> = mutableListOf()
    var backstack: List<Screen> = listOf(Screen.Welcome)
        private set


    fun navigate(action: BackstackAction<Screen>) {
        when (action) {
            is BackstackAction.Clear -> backstack = listOf()

            BackstackAction.Pop -> backstack = backstack.dropLast(1)
            is BackstackAction.PopMany -> backstack = backstack.dropLast(action.count)
            is BackstackAction.Push<Screen> -> backstack = backstack + action.key
            is BackstackAction.PushMany<Screen> -> backstack = backstack + action.keys
            is BackstackAction.Filter<Screen> -> backstack = backstack.filter(action.predicate)
            is BackstackAction.RemoveAll<Screen> -> backstack = backstack.filter { key ->
                key != action.key
            }

            is BackstackAction.RemoveLast<Screen> -> backstack = backstack.dropLastWhile { key ->
                key == action.key
            }

            is BackstackAction.Replace<Screen> -> backstack = action.keys
            is BackstackAction.ReplaceWith<Screen> -> backstack = listOf(action.key)
        }

        notifyListeners()
    }

    fun subscribe(callback: (Screen, List<Screen>) -> Unit) {
        _listeners.add(callback)
    }

    fun unsubscribe(callback: (Screen, List<Screen>) -> Unit) {
        _listeners.remove(callback)
    }

    private fun notifyListeners() {
        val current = backstack.lastOrNull() ?: error("The backstack should not be empty")

        _listeners.forEach { callback ->

            callback(current, backstack)
        }
    }
}
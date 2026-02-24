package dev.timray.messager.navigation

import androidx.navigation.NavDestination
import androidx.navigation3.runtime.NavKey

sealed interface BackstackAction<out T : NavKey> {
    class Clear<T : NavKey> : BackstackAction<T>
    class Pop<T : NavKey> : BackstackAction<T>
    data class PopMany<T : NavKey>(val count: Int) : BackstackAction<T>
    data class Push<T : NavKey>(val key: T) : BackstackAction<T>
    data class PushMany<T : NavKey>(val keys: List<T>) : BackstackAction<T>
    data class Filter<T : NavKey>(val predicate: (T) -> Boolean) : BackstackAction<T>
    data class RemoveAll<T : NavKey>(val key: T) : BackstackAction<T>
    data class RemoveLast<T : NavKey>(val key: T) : BackstackAction<T>
    data class Replace<T : NavKey>(val keys: List<T>) : BackstackAction<T>
    data class ReplaceWith<T : NavKey>(val key: T) : BackstackAction<T>
}
package dev.timray.messager.navigation

sealed interface BackstackAction<T> {
    object Clear: BackstackAction<Screen>
    object Pop: BackstackAction<Screen>
    data class PopMany(val count: Int) : BackstackAction<Any>
    data class Push<T>(val key: T): BackstackAction<T>
    data class PushMany<T>(val keys: List<T>) : BackstackAction<T>
    data class Filter<T>(val predicate: (T) -> Boolean) : BackstackAction<T>
    data class RemoveAll<T>(val key: T) : BackstackAction<T>
    data class RemoveLast<T>(val key: T) : BackstackAction<T>
    data class Replace<T>(val keys: List<T>) : BackstackAction<T>
    data class ReplaceWith<T>(val key: T) : BackstackAction<T>
}
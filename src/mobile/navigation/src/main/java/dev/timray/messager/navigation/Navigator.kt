package dev.timray.messager.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

abstract class Navigator<K : GroupKey>(
    private val initialStateFactory: () -> GroupNavigationState<K>,
) : AutoCloseable {
    constructor(destinationKey: DestinationNavKey<K>) :
        this(initialStateFactory = {
            GroupNavigationState(
                groupKey = destinationKey.groupKey,
                backstack = listOf(destinationKey),
                activeNavKey = destinationKey,
            )
        })

    private val lock = Any()

    var localNavigationState = initialStateFactory()

    val navigationStateFlow: StateFlow<GroupNavigationState<K>>
        field = MutableStateFlow(initialStateFactory())

    val key = localNavigationState.groupKey

    fun <G : GroupKey> getSubNavigationFlow(key: GroupDestinationNavKey<K, G>) {
    }

    fun getInitialState() = initialStateFactory()

    fun getNavigationFlow() {}

    open fun navigate(key: DestinationNavKey<K>) {
        updateState(localNavigationState.backstack + key)
    }

    fun replaceCurrent(key: DestinationNavKey<K>) {
        updateState(localNavigationState.backstack.dropLast(1) + key)
    }

    fun replaceAllWith(key: DestinationNavKey<K>) {
        updateState(listOf(key))
    }

    inline fun <reified N : DestinationNavKey<K>> popIfType() {
        if (localNavigationState.activeNavKey::class != N::class) {
            return
        }

        pop(1)
    }

    fun pop(n: Int = 1) {
        updateState(localNavigationState.backstack.dropLast(n))
    }

    fun popTo(key: DestinationNavKey<K>) {
        updateState { current ->
            current.dropLastWhile { navKey -> navKey != key }
        }
    }

    fun popToIfFound(key: DestinationNavKey<K>) {
        updateState { current ->
            when {
                current.contains(key) -> {
                    current.dropLastWhile { navKey -> navKey != key }
                }

                else -> {
                    current
                }
            }
        }
    }

    fun navigateOrPopTo(key: DestinationNavKey<K>) {
        updateState { current ->
            when {
                current.contains(key) -> {
                    current.dropLastWhile { navKey -> navKey != key }
                }

                else -> {
                    current + key
                }
            }
        }
    }

    fun reset() {
        updateState(initialStateFactory().backstack)
    }

    override fun close() {
        localNavigationState = initialStateFactory()
    }

    protected fun updateState(
        callback: (List<DestinationNavKey<K>>) -> List<DestinationNavKey<K>>,
    ) {
        updateState(callback(localNavigationState.backstack))
    }

    protected fun updateState(backStack: List<DestinationNavKey<K>>) =
        synchronized(lock) {
            val oldState = localNavigationState.copy()
            val current = backStack.lastOrNull()

            val updatedState =
                if (current != null) {
                    GroupNavigationState(
                        groupKey = current.groupKey,
                        activeNavKey = current,
                        backstack = backStack,
                    )
                } else {
                    initialStateFactory()
                }

            if (updatedState == oldState) {
                return@synchronized
            }

            localNavigationState = updatedState
            navigationStateFlow.tryEmit(updatedState)
        }
}

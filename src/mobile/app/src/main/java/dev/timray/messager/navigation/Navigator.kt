package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.NavDestination
import dev.timray.messager.navigation.dsl.BackStackListAction
import dev.timray.messager.navigation.dsl.NavEvent
import dev.timray.messager.navigation.dsl.NavigationContextImpl
import dev.timray.messager.navigation.dsl.NavigationScope
import dev.timray.messager.navigation.dsl.NavigationScopeImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton


data class Location<D : NavKey, K : BackStackKey<D>>(
    val backStackKey: K,
    val destination: NavKey
)

@Singleton
class Navigator {
    private val _state: InternalNavigationState
    private val navigationCoroutineScope = CoroutineScope(Dispatchers.Default)
    private val _navStateFlow = MutableSharedFlow<NavigationState>()
    val navStateFlow: SharedFlow<NavigationState> get() = _navStateFlow

    /*
    *  Constructor to be used exclusively during testing to load initial state data.
    */
    constructor(state: InternalNavigationState) {
        _state = state
    }

    val currentLocation
        get() = Location(
            backStackKey = _state.activeBackStackKey,
            destination = _state.activeDestination
        )

    @Inject
    constructor() : this(InternalNavigationState())


    fun navigate(callback: NavigationScope.() -> Unit) =
        NavigationScopeImpl(_state).run {
            callback()
            updateState(events)
        }

    fun setStartLocation(backStackKey: BackStackKey<NavDestination>, destination: NavDestination) {
        _state.startLocation = Location(backStackKey, destination)
    }


    fun disallowRoutes(vararg keys: BackStackKey<NavKey>) {
        _state.disallowedBackStackKeys = keys.toList()
    }

    fun disallowRoutes(provider: () -> List<BackStackKey<NavKey>>) {
        _state.disallowedBackStackKeys = provider()
    }

    fun dispatch() {
        val publicState = _state.toState()
        navigationCoroutineScope.launch {
            _navStateFlow.emit(publicState)
        }
    }

    private fun updateState(events: List<NavEvent>) {
        val currentBackStackKey = _state.activeBackStackKey
        events.forEach { executeEvent(it) }
        removeDisallowedRoutes()
        insureNonEmpty()
        _state.backStackKeyChanged = _state.let { currentBackStackKey == it.activeBackStackKey }
        dispatch()
    }

    private fun executeEvent(event: NavEvent?) {
        when (event) {
            is NavEvent.UpdateBackStackList -> applyBackStackListUpdates(event.action)
            is NavEvent.UpdateStack<*, BackStackKey<*>> -> applyBackStackUpdates(
                event.backStackKey,
                event.action
            )

            NavEvent.GoToStart -> goToStart()
            is NavEvent.GoToStartIf -> {
                val predicate = event.predicate
                NavigationContextImpl(
                    activeLocation = Location(
                        backStackKey = _state.activeBackStackKey,
                        destination = _state.activeDestination as NavDestination
                    ),
                    activeBackStack = _state.activeBackStack,
                    authenticationRequired = _state.activeBackStackKey.requireAuthorization
                ).apply {
                    if (predicate()) {
                        return
                    }
                }

                goToStart()
            }

            is NavEvent.RemoveBackStack<*, *> -> {}

            is NavEvent.RemoveBackStacks -> {}

            null -> error("")
        }


    }

    private fun insureNonEmpty() {
        if (!_state.isEmpty) {
            return
        }

        goToStart()
    }

    private fun goToStart() {
        _state.backStackKeyStack = listOf(_state.startLocation.backStackKey)
        _state.backStackMap = mapOf(
            Pair(
                _state.startLocation.backStackKey,
                listOf(_state.startLocation.destination)
            )
        )
    }

    private fun removeDisallowedRoutes() {
        val disallowedKeys = _state.disallowedBackStackKeys
        _state.backStackMap.filter { it.key !in disallowedKeys }
        _state.backStackKeyStack.filter { it !in disallowedKeys }
    }

    private fun applyBackStackUpdates(
        backStackKey: BackStackKey<NavKey>,
        action: BackstackAction<NavKey>
    ) {
        val backStackMutableMap = _state.backStackMap.toMutableMap()
        val currentBackStackKey = _state.backStackKeyStack.lastOrNull()

        if (backStackMutableMap[backStackKey] == null) {
            backStackMutableMap[backStackKey] = listOf()
        }

        val backStack = backStackMutableMap[backStackKey]!!
        val keyStack = _state.backStackKeyStack

        val updatedStack = when (action) {
            is BackstackAction.Clear<NavKey> -> listOf()

            is BackstackAction.Filter<NavKey> -> {
                backStack.filter(action.predicate)
            }

            is BackstackAction.Pop<NavKey> -> {
                backStack.dropLast(1)
            }

            is BackstackAction.PopMany<NavKey> -> {
                backStack.dropLast(action.count)
            }

            is BackstackAction.Push<NavKey> -> {
                backStack + action.key
            }

            is BackstackAction.PushMany<NavKey> -> {
                backStack + action.keys
            }

            is BackstackAction.RemoveAll<NavKey> -> {
                backStack.filter { it == action.key }
            }

            is BackstackAction.RemoveLast<NavKey> -> backStack.dropLastWhile { it == action.key }
            is BackstackAction.Replace<NavKey> -> action.keys
            is BackstackAction.ReplaceWith<NavKey> -> listOf(action.key)
        }

        if (!updatedStack.isEmpty()) {
            backStackMutableMap[backStackKey] = updatedStack
            _state.backStackMap = backStackMutableMap

            if (currentBackStackKey != backStackKey) {
                _state.backStackKeyStack += backStackKey
            }

            return
        }

        _state.backStackKeyStack = keyStack.filter { it != backStackKey }
        _state.backStackMap.filter { it.key != backStackKey }
    }

    private fun applyBackStackListUpdates(action: BackStackListAction) {
        val mutableBackStackMap = _state.backStackMap.toMutableMap()
        val keyStack = _state.backStackKeyStack

        when (action) {
            BackStackListAction.Clear -> {
                _state.backStackMap = mapOf()
                _state.backStackKeyStack = listOf()
            }

            BackStackListAction.Pop -> {
                val backStackKey = keyStack.lastOrNull() ?: return
                mutableBackStackMap.remove(backStackKey)
                _state.backStackMap = mutableBackStackMap
                _state.backStackKeyStack = keyStack.dropLast(1)
            }

            is BackStackListAction.RemoveByKeys -> {
                _state.backStackKeyStack = keyStack.filter { it !in action.list }
                _state.backStackMap = mutableBackStackMap.filter { it.key !in action.list }
            }
        }
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        private fun <T> castList(list: List<*>?): List<T>? = list as? List<T>?
    }
}

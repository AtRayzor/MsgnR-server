package dev.timray.messager.navigation.dsl

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.BackStackKey
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.Location
import dev.timray.messager.navigation.InternalNavigationState
import dev.timray.messager.navigation.destinations.NavDestination


@DslMarker
annotation class NavigationScopeMarker

@NavigationScopeMarker
interface NavigationScope {
    fun <D : NavKey, K : BackStackKey<D>> updateStack(
        backStackKey: K,
        updater: UpdateBackStackScope<D>.() -> Unit
    )

    fun updateStack(
        updater: UpdateBackStackScope<NavKey>.() -> Unit
    )

    fun goToStart()
    fun goToStartIf(predicate: NavigationContext.() -> Boolean)
    fun updateBackStackList(updater: BackStackListUpdateScope.() -> Unit)
}

class NavigationScopeImpl(private val state: InternalNavigationState) : NavigationScope {
    val _events: MutableList<NavEvent> = mutableListOf()

    val events: List<NavEvent> get() = _events

    override fun <D : NavKey, K : BackStackKey<D>> updateStack(
        backStackKey: K,
        updater: UpdateBackStackScope<D>.() -> Unit
    ) {
        UpdateBackStackScopeImpl(
            backStackKey = backStackKey,
            setEventCallback = { _events.add(it) })
            .apply { updater() }
    }

    override fun updateStack(
        updater: UpdateBackStackScope<NavKey>.() -> Unit
    ): Unit = updateStack(state.activeBackStackKey, updater = updater)

    override fun goToStart() {
        _events.add(NavEvent.GoToStart)
    }

    override fun goToStartIf(predicate: NavigationContext.() -> Boolean) {
        NavigationContextImpl(
            activeLocation = Location(
                state.activeBackStackKey,
                state.activeDestination as NavDestination
            ),
            activeBackStack = state.activeBackStack,
            authenticationRequired = state.activeBackStackKey.requireAuthorization
        ).apply { _events.add(NavEvent.GoToStartIf(predicate)) }
    }

    override fun updateBackStackList(updater: BackStackListUpdateScope.() -> Unit) {
        BackStackListUpdateScopeImpl(setEventCallback = {_events.add(it)})
            .apply { updater() }
    }
}

@DslMarker
annotation class BackStackListUpdateScopeMarker

@BackStackListUpdateScopeMarker
interface BackStackListUpdateScope {
    fun pop()
    fun removeByKeys(vararg keys: BackStackKey<*>)
    fun clear()
}


class BackStackListUpdateScopeImpl(val setEventCallback: (NavEvent.UpdateBackStackList) -> Unit) :
    BackStackListUpdateScope {
    override fun pop() = setEvent(BackStackListAction.Pop)

    override fun removeByKeys(vararg keys: BackStackKey<*>) =
        setEvent(BackStackListAction.RemoveByKeys(keys.toList()))

    override fun clear() = setEvent(BackStackListAction.Clear)

    private fun setEvent(action: BackStackListAction) = setEventCallback(
        NavEvent.UpdateBackStackList(action)
    )
}

@DslMarker
annotation class NavigationContextMarker

@NavigationContextMarker
interface NavigationContext {
    val activeLocation: Location<*, *>
    val activeBackStack: List<*>
    val authenticationRequired: Boolean
}

class NavigationContextImpl(
    override val activeLocation: Location<*, *>,
    override val activeBackStack: List<*>,
    override val authenticationRequired: Boolean,
) : NavigationContext

sealed class BackStackListAction {
    object Clear : BackStackListAction()
    object Pop : BackStackListAction()
    data class RemoveByKeys(val list: List<BackStackKey<*>>) : BackStackListAction()
}

sealed class NavEvent {
    data class UpdateStack<D : NavKey, out K : BackStackKey<D>>(
        val action: BackstackAction<D>,
        val backStackKey: K,
    ) : NavEvent()

    data class UpdateBackStackList(val action: BackStackListAction) : NavEvent()

    data class RemoveBackStack<D : NavKey, K : BackStackKey<D>>(val backStackKey: K) : NavEvent()
    data class RemoveBackStacks(val keys: List<BackStackKey<*>>) : NavEvent()
    object GoToStart : NavEvent()
    data class GoToStartIf(val predicate: NavigationContext.() -> Boolean) :
        NavEvent()
}

@DslMarker
annotation class UpdateBackStackScopeMarker

@UpdateBackStackScopeMarker
interface UpdateBackStackScope<D : NavKey> {
    fun clear()
    fun push(destination: D)
    fun pop()
    fun pop(count: Int)
    fun filter(predicate: (D) -> Boolean)
    fun removeAll(destination: D)
    fun removeLast(destination: D)
    fun replaceStack(newStack: List<D>)
    fun replaceWith(destination: D)
}


class UpdateBackStackScopeImpl<D : NavKey, K : BackStackKey<D>>(
    private val backStackKey: K,
    private val setEventCallback: (NavEvent.UpdateStack<D, K>) -> Unit
) :
    UpdateBackStackScope<D> {
    override fun clear() {
        setEvent(BackstackAction.Clear())
    }

    override fun push(destination: D) {
        setEvent(BackstackAction.Push(destination))
    }

    override fun pop() {
        setEvent(BackstackAction.Pop())
    }

    override fun pop(count: Int) {
        setEvent(BackstackAction.PopMany(count))
    }

    override fun filter(predicate: (D) -> Boolean) {
        setEvent(BackstackAction.Filter(predicate))
    }

    override fun removeAll(destination: D) {
        setEvent(BackstackAction.RemoveAll(destination))
    }

    override fun removeLast(destination: D) {
        setEvent(BackstackAction.RemoveLast(destination))
    }

    override fun replaceStack(newStack: List<D>) {
        setEvent(BackstackAction.Replace(newStack))
    }

    override fun replaceWith(destination: D) {
        setEvent(BackstackAction.ReplaceWith(destination))
    }

    private fun setEvent(action: BackstackAction<D>) = setEventCallback(
        NavEvent.UpdateStack(action, backStackKey)
    )
}
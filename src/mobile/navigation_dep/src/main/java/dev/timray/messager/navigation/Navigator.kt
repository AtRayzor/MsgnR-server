package dev.timray.messager.navigation

import android.util.Log
import dev.timray.messager.navigation.dsl.NavigationScope
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class Location<G : NavEntryGroupKey, K : BaseNavDestinationKey>(
    val groupKey: G,
    val destinationKey: K,
)

abstract class Navigator(
    initialState: NavigationState,
) {
    val stateFlow: StateFlow<NavigationState>
        field = MutableStateFlow(initialState)

    val state = stateFlow.value

    fun navigate(callback: NavigationScope.() -> Unit) {
        val activeKeys =
            state.backStack
                .groupBy { it }
                .keys
        val activeGroups =
            state.backStack
                .groupBy { it.group }
                .keys

        val updated =
            NavigationScope(state).run {
                callback()
                updatedBackstack
            }

        stateFlow.update { currentState ->
            val validBackStack = updated.ifEmpty { listOf(currentState.startNavDestinationKey) }
            val removedKeys = activeKeys - validBackStack.groupBy { it }.keys
            val removedGroups = activeGroups - validBackStack.groupBy { it.group }.keys
            val newActiveKey = validBackStack.last()

            Log.i("Navigator", "Navigating to $newActiveKey.")

            currentState

            currentState.copy(
                backStack = validBackStack,
                activeKey = newActiveKey,
                activeGroupKey = newActiveKey.group,
                removedKeys = removedKeys.toList(),
                removedGroups = removedGroups.toList(),
            )
        }
    }

    suspend fun navigateWithSuspend(callback: NavigationScope.() -> Unit) =
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                try {
                    navigate(callback)
                    continuation.resume(Unit)
                } catch (exc: Exception) {
                    continuation.resumeWithException(exc)
                }
            }
        }

    fun setStartLocation(destination: BaseNavDestinationKey) {
        stateFlow.update { it.copy(startNavDestinationKey = destination) }
    }

    fun disallowRoutes(vararg keys: NavEntryGroupKey) {
        stateFlow.update { it.copy(forbiddenGroups = keys.toList()) }
    }

    fun disallowRoutes(provider: () -> List<NavEntryGroupKey>) {
        stateFlow.update { it.copy(forbiddenGroups = provider()) }
    }
}

package dev.timray.messager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.NavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination


inline fun <reified D : NavKey > EntryProviderScope<NavKey>.locationEntry(
    backStackKey: BackStackKey<*>,
    scopeToBackStackKey: Boolean = true,
    noinline content: @Composable (D) -> Unit
) = entry<D>(
    clazzContentKey = { createContentKey(it, backStackKey) },
    metadata = createEntryMetadata(backStackKey, scopeToBackStackKey),
    content = { content(it) }
)

inline fun createContentKey(destination: NavKey, backStackKey: BackStackKey<NavKey>): Any {
    if (destination !is NavDestination) {
        return destination.toString()
    }

    return "$backStackKey:$destination"
}

inline fun <reified D : NavKey, reified K : BackStackKey<D>> createEntryMetadata(
    backStackKey: K,
    scopeToBackStackKey: Boolean
): Map<String, Any> {
    val map = mutableMapOf<String, Any>()
    map["BACK_STACK_KEY"] = backStackKey

    return map
}

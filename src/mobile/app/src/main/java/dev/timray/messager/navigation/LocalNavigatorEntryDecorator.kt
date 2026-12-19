package dev.timray.messager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntryDecorator

class LocalNavigatorEntryDecorator<T : Any>(
    val navigatorMap: Map<GroupKey, Navigator<out GroupKey>>,
) : NavEntryDecorator<T>(decorate = { entry ->
        CompositionLocalProvider(
            LocalNavigatorMap provides navigatorMap,
        ) {
            entry.Content()
        }
    })

@Composable
fun <T : Any> rememberLocalNavigatorEntryDecorator(
    groupKey: GroupKey,
    navigator: Navigator<out GroupKey>,
): LocalNavigatorEntryDecorator<T> =
    LocalNavigatorMap.current.let { map ->
        remember(map, groupKey, navigator) {
            LocalNavigatorEntryDecorator(map + (groupKey to navigator))
        }
    }

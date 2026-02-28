package dev.timray.messager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavigatorProvider
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey

typealias RouteKey<T> = BackStackKey<T>

data class NavigationRoute<D : NavKey, K : RouteKey<D>>(
    val key: K,
    val decoratorProvider: (@Composable () -> List<NavEntryDecorator<D>>)? = null,
    val requiredAuthorization: Boolean = false,
)



val MAIN_NAVIGATION_ROUTE_MAP = mapOf<RouteKey<*>, NavigationRoute<*, *>>(
    PublicBackStackKey to NavigationRoute(key = PublicBackStackKey),
    AppBackStackKey to NavigationRoute(key = AppBackStackKey),
)
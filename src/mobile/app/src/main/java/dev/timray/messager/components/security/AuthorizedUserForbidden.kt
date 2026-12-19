package dev.timray.messager.components.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import dev.timray.messager.app.LocalAccountState
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.services.state.AccountState

@Composable
fun AuthorizedUsersForbidden(targetOnFailure: (() -> DestinationNavKey<AppGroupKey>)? = null) {
    val accountState = LocalAccountState.current
    val navigator = getSharedNavigator(AppGroupKey)

    LaunchedEffect(accountState) {
        if (accountState is AccountState.Authorized) {
            return@LaunchedEffect
        }

        navigator.navigate(targetOnFailure?.invoke() ?: HomeScreensKey)
    }
}

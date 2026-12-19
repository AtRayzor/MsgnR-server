package dev.timray.messager.components.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.app.LocalAccountState
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.services.state.AccountState

@Composable
inline fun <reified S> AuthorizationRequired(
    noinline targetOnFailure: (() -> DestinationNavKey<AppGroupKey>)? = null,
)
    where S : AccountState.Authorized {
    val accountState = LocalAccountState.current
    val navigator = getSharedNavigator(AppGroupKey)
    val owner = LocalLifecycleOwner.current
    val lifecycleState by owner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()

    LaunchedEffect(accountState, lifecycleState) {
        if (!lifecycleState.isAtLeast(Lifecycle.State.STARTED) || accountState is S) {
            return@LaunchedEffect
        }

        navigator.navigate(targetOnFailure?.invoke() ?: HomeScreensKey)
    }
}

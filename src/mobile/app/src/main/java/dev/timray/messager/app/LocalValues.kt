package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.layout.LocalWindowSize
import dev.timray.messager.layout.rememberWindowSize
import dev.timray.messager.navigation.Location
import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.navigation.Navigator


typealias AuthorizedUserInfo = UserInfo.Onboarded


val LocalUserInfo = compositionLocalOf<AuthorizedUserInfo?> { null }
val LocalNavigator = compositionLocalOf<Navigator?> { null }
val LocalNavLocation = compositionLocalOf<Location<*, *>?> { null }

val LocalNavState = compositionLocalOf<NavigationState?> { null }

val ProvidableCompositionLocal<NavigationState?>.currentOrThrow
    @Composable get() = current
        ?: error("The navigations state has not yet been initialized.")

val ProvidableCompositionLocal<AuthorizedUserInfo?>.currentOrThrow
    @Composable get() = current
        ?: error("An unauthorized user tried to access a restricted route.")

val ProvidableCompositionLocal<Navigator?>.currentOrThrow
    @Composable get() = current
        ?: error("No navigator is not available.")

val ProvidableCompositionLocal<Location<*, *>?>.currentOrThrow
    @Composable get() = current
        ?: error("No navigation location has been set.")

@Composable
fun SharedLocalValuesProvider(
    userInfo: UserInfo.Onboarded?,
    navigator: Navigator,
    navState: NavigationState,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalNavLocation provides navState.currentLocation,
        LocalNavState provides navState,
        LocalWindowSize provides rememberWindowSize(),
        LocalUserInfo provides userInfo
    ) {
        CompositionLocalProvider() {
            content()
        }
    }
}
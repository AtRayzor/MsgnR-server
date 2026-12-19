package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.layout.LocalWindowSize
import dev.timray.messager.layout.rememberWindowSize
import dev.timray.messager.navigation.Location
import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.getLocation
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey


typealias AuthorizedUserInfo = UserInfo.Onboarded


val LocalUserInfo = compositionLocalOf<UserInfo?> { null }
val LocalFullyAuthorizedUserInfo = compositionLocalOf<AuthorizedUserInfo?> { null }
val LocalNavigator = compositionLocalOf<Navigator?> { null }
val LocalNavLocation = compositionLocalOf<Location<NavEntryGroupKey, BaseNavDestinationKey>?> { null }

val LocalNavState = compositionLocalOf<NavigationState?> { null }

val ProvidableCompositionLocal<NavigationState?>.currentOrThrow
    @Composable get() = current
        ?: error("The navigations state has not yet been initialized.")

val ProvidableCompositionLocal<AuthorizedUserInfo?>.currentOrThrow
    @Composable get() = current
        ?: error("An unauthorized user tried to access a restricted route.")


val ProvidableCompositionLocal<UserInfo?>.currentOrThrow
    @Composable get() = current
        ?: error("An unauthorized user tried to access a restricted route.")

val ProvidableCompositionLocal<Navigator?>.currentOrThrow
    @Composable get() = current
        ?: error("No navigator is not available.")

val ProvidableCompositionLocal<Location<NavEntryGroupKey, BaseNavDestinationKey>?>.currentOrThrow
    @Composable get() = current
        ?: error("No navigation location has been set.")

@Composable
fun SharedLocalValuesProvider(
    userInfo: UserInfo?,
    navigator: Navigator,
    navState: NavigationState,
    content: @Composable () -> Unit
) {
    val fullyAuthorizedUserInfo = userInfo as? UserInfo.Onboarded

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalNavLocation provides navState.getLocation(),
        LocalNavState provides navState,
        LocalWindowSize provides rememberWindowSize(),
        LocalUserInfo provides userInfo,
        LocalFullyAuthorizedUserInfo provides fullyAuthorizedUserInfo,
    ) {
        CompositionLocalProvider() {
            content()
        }
    }
}
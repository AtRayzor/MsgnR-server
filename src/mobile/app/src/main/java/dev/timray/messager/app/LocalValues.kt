package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.Location
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.utils.localTicks
import dev.timray.messager.utils.rememberTimeTicks


typealias LocalUserInfo = UserInfo.Onboarded


val localUserInfo = compositionLocalOf<LocalUserInfo?> { null }
val localNavigator = compositionLocalOf<Navigator?> { null }
val localNavLocation = compositionLocalOf<Location<*, *>?> { null }


val ProvidableCompositionLocal<LocalUserInfo?>.currentOrThrow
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
    navigator: Navigator,
    location: Location<*, *>,
    content: @Composable () -> Unit
) {
    val ticks = rememberTimeTicks()

    CompositionLocalProvider(localTicks provides ticks) {
        CompositionLocalProvider(localNavigator provides navigator) {
            CompositionLocalProvider(localNavLocation provides location) {
                content()
            }
        }
    }
}
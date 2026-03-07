package dev.timray.messager.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.SceneStrategy
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.screens.auth.signin.AuthSceneStrategy


@Composable
fun rememberSceneStrategy(): SceneStrategy<NavKey> {
    val location = LocalNavLocation.currentOrThrow
    val windowSize = LocalWindowSize.current

    return remember(location.backStackKey) {
        when (location.backStackKey) {
            AppBackStackKey -> {
                when (windowSize) {
                    WindowSize.Compact -> SinglePaneAppSceneStrategy()
                    WindowSize.Medium, WindowSize.Expanded -> TwoPaneMaxAppSceneStrategy()
                }
            }

            RegistrationBackStackKey, SignInBackStackKey -> AuthSceneStrategy(windowSize)
            else -> SinglePaneWithScaffoldSceneStrategy()
        }
    }
}
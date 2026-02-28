package dev.timray.messager.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.SceneStrategy
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.localNavLocation
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.BackStackKey

fun sceneStrategyFactory(key: BackStackKey<*>): SceneStrategy<NavKey> {
    return when (key) {
        AppBackStackKey -> AppSceneStrategy()
        else -> SinglePaneWithScaffoldSceneStrategy()
    }
}


@Composable
fun rememberSceneStrategy(): SceneStrategy<NavKey> {
    val location = localNavLocation.currentOrThrow

    return remember(location.backStackKey) {
        sceneStrategyFactory(location.backStackKey)
    }
}
package dev.timray.messager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.ui.NavDisplay
import dev.timray.messager.layout.DefaultLayoutSceneDecoratorStrategy

@Composable
inline fun <reified K : GroupKey, reified VM : NavigationViewModel<K>> LocalNavDisplay(
    groupKey: K,
    entryDecorators: List<NavEntryDecorator<DestinationNavKey<K>>> = emptyList(),
    sceneStrategies: List<SceneStrategy<DestinationNavKey<K>>> = emptyList(),
    sceneDecoratorStrategies: List<SceneDecoratorStrategy<DestinationNavKey<K>>> = emptyList(),
) {
    LocalNavDisplay(
        viewModel = sharedViewModel<VM>(groupKey),
        entryDecorators = entryDecorators,
        sceneStrategies = sceneStrategies,
        sceneDecoratorStrategies = sceneDecoratorStrategies,
    )
}

@Composable
inline fun <reified K : GroupKey, reified VM : NavigationViewModel<K>> LocalNavDisplay(
    viewModel: VM,
    entryDecorators: List<NavEntryDecorator<DestinationNavKey<K>>> = emptyList(),
    sceneStrategies: List<SceneStrategy<DestinationNavKey<K>>> = emptyList(),
    sceneDecoratorStrategies: List<SceneDecoratorStrategy<DestinationNavKey<K>>> = emptyList(),
) {
    val groupKey = viewModel.navigator.key
    val navState by viewModel.navigationState.collectAsStateWithLifecycle()
    val navigator = viewModel.navigator
    val screenSet = viewModel.screenSet

    CompositionLocalProvider(LocalGroupKey provides groupKey) {
        NavDisplay<DestinationNavKey<K>>(
            backStack = navState.backstack,
            onBack = { navigator.pop() },
            sceneStrategies = sceneStrategies,
            sceneDecoratorStrategies =
                listOf<SceneDecoratorStrategy<DestinationNavKey<K>>>(
                    DefaultLayoutSceneDecoratorStrategy(),
                ) + sceneDecoratorStrategies,
            entryDecorators =
                listOf<NavEntryDecorator<DestinationNavKey<K>>>(
                    LocalViewModelStoreOwnerDecorator(),
                    rememberLocalNavigatorEntryDecorator(groupKey, navigator),
                ) + entryDecorators,
            entryProvider =
                entryProvider {
                    screenSet.forEach { view -> view.entryProvider(this) }
                },
        )
    }
}

@Suppress("UNCHECKED_CAST")
@Composable
fun getSharedNavigator() = getSharedNavigator(LocalGroupKey.current)

@Suppress("UNCHECKED_CAST")
@Composable
fun <K : GroupKey> getSharedNavigator(key: K) =
    LocalNavigatorMap.current.let { map ->
        map[key] as? Navigator<K>
            ?: error("No navigator was found matching the group with key '$key'.")
    }

@Suppress("UNCHECKED_CAST")
@Composable
fun <K : GroupKey, D : DestinationNavKey<K>> getLocalNavigatorFor(destinationKey: D) =
    getSharedNavigator(destinationKey.groupKey)

@Suppress("UNCHECKED_CAST")
@Composable
fun getLocalNavigatorForBase(destinationKey: DestinationNavKeyBase) =
    getSharedNavigator(destinationKey.groupKey)

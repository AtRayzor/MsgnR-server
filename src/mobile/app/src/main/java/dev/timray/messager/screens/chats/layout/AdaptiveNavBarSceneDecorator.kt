package dev.timray.messager.screens.chats.layout

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import dev.timray.messager.layout.BottomNavBaseScaffold
import dev.timray.messager.layout.SideNavRailBaseScaffold
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.GroupKey
import dev.timray.messager.navigation.LocalGroupKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.screens.chats.components.AppBottomBar
import dev.timray.messager.screens.chats.components.BottomBarActions
import dev.timray.messager.work.utils.emojis.WindowSize
import dev.timray.messager.work.utils.emojis.rememberWindowSize

class AdaptiveNavBarSceneDecoratorStrategy<T : Any>(
    val windowSize: WindowSize,
    val groupKey: GroupKey,
) : SceneDecoratorStrategy<T> {
    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> =
        AdaptiveNavBarDecoratorScene(
            key = scene::class to scene.key,
            entries = scene.entries,
            previousEntries = scene.previousEntries,
            metadata = scene.metadata,
            sceneToDecorate = scene,
            layout = getLayoutForWindowSize(windowSize),
        )
}

private fun getLayoutForWindowSize(
    windowSize: WindowSize,
): @Composable (@Composable () -> Unit) -> Unit =
    when (windowSize) {
        WindowSize.Compact -> ::BottomBarLayout
        WindowSize.Medium -> ::NavRailLayout
        WindowSize.Expanded -> ::WideNavRailLayout
    }

@Composable
fun <T : Any> rememberAdaptiveNavBarSceneDecoratorStrategy():
    AdaptiveNavBarSceneDecoratorStrategy<T> {
    val windowSize = rememberWindowSize()
    val groupKey = LocalGroupKey.current

    return remember(
        windowSize,
        groupKey,
    ) { AdaptiveNavBarSceneDecoratorStrategy(windowSize, groupKey) }
}

data class AdaptiveNavBarDecoratorScene<T : Any>(
    override val key: Any,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
    override val metadata: Map<String, Any>,
    val sceneToDecorate: Scene<T>,
    val layout: @Composable (@Composable () -> Unit) -> Unit,
) : Scene<T> {
    override val content: @Composable (() -> Unit) = {
        layout { sceneToDecorate.content() }
    }
}

@Composable
private fun DecoratedContentWrapper(
    paddingValues: PaddingValues,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalScaffoldPaddingValues provides paddingValues) {
        Surface(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
private fun BottomBarLayout(content: @Composable () -> Unit) {
    BottomNavBaseScaffold(
        bottomNavBar = {
            AppBottomBar {
                BottomBarActions()
            }
        },
    ) {
        content()
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NavRailLayout(content: @Composable () -> Unit) {
    val sharedNavigator = getSharedNavigator(AppGroupKey)

    SideNavRailBaseScaffold(
        sideNav = {
            NavigationRail {
                NavigationRailItem(
                    selected = sharedNavigator.key == ChatScreensKey,
                    onClick = { sharedNavigator.navigate(ChatScreensKey) },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Chats") },
                )
                NavigationRailItem(
                    selected = sharedNavigator.key == ChatScreensKey,
                    onClick = { sharedNavigator.navigate(ChatScreensKey) },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Chats") },
                )

                NavigationRailItem(
                    selected = false,
                    onClick = {},
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Calls") },
                )
            }
        },
    ) {
        content()
    }
}

val WideNavigationRailState.isExpanded: Boolean
    get() = targetValue == WideNavigationRailValue.Expanded

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WideNavRailLayout(content: @Composable () -> Unit) {
    val sharedNavigator = getSharedNavigator(AppGroupKey)
    val state = rememberWideNavigationRailState()

    SideNavRailBaseScaffold(
        sideNav = {
            WideNavigationRail(state = state) {
                WideNavigationRailItem(
                    railExpanded = state.isExpanded,
                    selected = sharedNavigator.key == ChatScreensKey,
                    onClick = { sharedNavigator.navigate(ChatScreensKey) },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Chats") },
                )
                WideNavigationRailItem(
                    railExpanded = state.isExpanded,
                    selected = sharedNavigator.key == ChatScreensKey,
                    onClick = { sharedNavigator.navigate(ChatScreensKey) },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Chats") },
                )

                WideNavigationRailItem(
                    railExpanded = state.isExpanded,
                    selected = false,
                    onClick = {},
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = null,
                        )
                    },
                    label = { Text("Calls") },
                )
            }
        },
    ) {
        content()
    }
}

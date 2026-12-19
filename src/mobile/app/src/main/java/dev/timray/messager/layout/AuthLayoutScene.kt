package dev.timray.messager.layout

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.navigation.DestinationNavKeyBase
import dev.timray.messager.navigation.GroupKey
import dev.timray.messager.navigation.getSharedNavigator

data class AuthActionsProvider<T : Any>(
    val actions: (@Composable ColumnScope.(T) -> Unit)? = null,
)

class AuthLayoutSceneStrategy<T : Any>(
    private val destination: T?,
    private val actionsProvider: AuthActionsProvider<T>,
) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (entries.isEmpty() || destination == null) {
            return null
        }

        val current = entries.last()
        val config = current.metadata[AuthLayoutMetadataKey] ?: return null
        val previous = entries.dropLast(1)

        return AuthLayoutScene(
            currentEntry = current,
            destinationKey = destination,
            config = config,
            actions = actionsProvider.actions,
            entries = previous,
            key = current.contentKey,
            previousEntries = previous,
        )
    }

    object AuthLayoutMetadataKey : NavMetadataKey<AuthLayoutConfig>

    data class AuthLayoutConfig(
        val title: String,
        val subTitle: String? = null,
        val instructions: String? = null,
    )
}

@Composable
inline fun <reified K : DestinationNavKeyBase> rememberAuthLayoutSceneStrategy(
    groupKey: GroupKey,
    provider: AuthActionsProvider<K>,
): AuthLayoutSceneStrategy<K> {
    val navigator = getSharedNavigator(groupKey)
    val state by navigator.navigationStateFlow.collectAsStateWithLifecycle()

    return remember(state.activeNavKey, provider) {
        AuthLayoutSceneStrategy(destination = state.activeNavKey as? K, provider)
    }
}

@Composable
inline fun <reified K : DestinationNavKeyBase> rememberAuthLayoutSceneStrategy(
    groupKey: GroupKey,
    noinline actions: (@Composable ColumnScope.(K) -> Unit)? = null,
): AuthLayoutSceneStrategy<K> {
    val navigator = getSharedNavigator(groupKey)
    val state by navigator.navigationStateFlow.collectAsStateWithLifecycle()

    return remember(state.activeNavKey, actions) {
        AuthLayoutSceneStrategy(destination = state.activeNavKey as? K, AuthActionsProvider(actions))
    }
}

data class AuthLayoutScene<T : Any>(
    val currentEntry: NavEntry<T>,
    val config: AuthLayoutSceneStrategy.AuthLayoutConfig,
    val actions: (@Composable ColumnScope.(T) -> Unit)?,
    val destinationKey: T,
    override val entries: List<NavEntry<T>>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val content: @Composable (() -> Unit) = {
    }
}

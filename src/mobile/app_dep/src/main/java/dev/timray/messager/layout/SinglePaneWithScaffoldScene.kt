package dev.timray.messager.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import kotlinx.serialization.Serializable

data class SinglePaneWithScaffoldScene<T : NavKey>(
    override val key: Any,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {

    override val content: @Composable (() -> Unit)
        get() = {
            Scaffold { paddingValues ->
                Surface(modifier = Modifier.padding(paddingValues)) {
                    entries[0].Content()
                }
            }
        }
}

class SinglePaneWithScaffoldSceneStrategy<T : NavKey> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull() ?: return null
        val key = Pair(BaseSceneKey, currentEntry.contentKey)

        return SinglePaneWithScaffoldScene(
            key = key,
            entries=listOf(currentEntry),
            previousEntries = entries.dropLast(1)
        )
    }

    @Serializable
   private object BaseSceneKey
}

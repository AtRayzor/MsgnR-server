package dev.timray.messager.layout.scenes

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

class EmptyScene<T : Any>(
    override val key: Any,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {

    override val content: @Composable (() -> Unit)
        get() = { }
}

class EmptySceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T> {
        val currentEntry = entries.last()
        val previous = entries.dropLast(1)

        return EmptyScene(
            key = currentEntry.contentKey,
            entries = listOf(currentEntry),
            previousEntries = previous
        )
    }

}
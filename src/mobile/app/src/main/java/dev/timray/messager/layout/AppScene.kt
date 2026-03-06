package dev.timray.messager.layout

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination


data class AppScene<T : Any>(
    val contentEntry: NavEntry<AppNavDestination>,
    val modalEntries: List<NavEntry<AppNavDestination>>,
    val activeModalEntry: NavEntry<AppNavDestination>?,
    override val entries: List<NavEntry<T>>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {

    @OptIn(ExperimentalMaterial3Api::class)
    override val content: @Composable (() -> Unit)
        get() = {
            contentEntry.Content()
            if (activeModalEntry != null) {
                AppFullScreenModal { activeModalEntry.Content() }
            }
        }
}

class AppSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull { isContentDestination(it.contentKey) }
            ?: error("No content entry was found.")
        val modalEntries = entries.takeLastWhile { it.contentKey != currentEntry.contentKey }
        val previousEntries = entries.run {
            val activeEntryCount = modalEntries.size + 1
            val remainingEntryCount = size - activeEntryCount
            if (remainingEntryCount > 0) entries.take(remainingEntryCount) else listOf()
        }
        val activeModalEntry = modalEntries.lastOrNull() as? NavEntry<AppNavDestination>
        val key = Pair(AppBackStackKey, currentEntry.contentKey)

        return AppScene(
            key = key,
            contentEntry = currentEntry as NavEntry<AppNavDestination>,
            modalEntries = modalEntries as List<NavEntry<AppNavDestination>>,
            activeModalEntry = activeModalEntry,
            entries = entries,
            previousEntries = previousEntries
        )
    }

    companion object {
        private fun isContentDestination(destination: Any) =
            destination is AppNavDestination.ChatList
                    || (destination is String && destination.startsWith("$AppBackStackKey:ChatList"))

    }
}
package dev.timray.messager.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.layout.chats.AppDoublePaneLayout
import dev.timray.messager.layout.chats.AppFullScreenModal
import dev.timray.messager.layout.chats.SinglePaneAppLayout
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.ui.theme.LocalColorScheme


data class SinglePaneAppScene<T : Any>(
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
            SinglePaneAppLayout {
                contentEntry.Content()
            }
            if (activeModalEntry != null) {

                AppFullScreenModal { activeModalEntry.Content() }
            }
        }
}


data class TwoPaneMaxAppScene<T : Any>(
    private val activePaneCount: Int,
    private val leftPaneEntry: NavEntry<T>,
    private val rightPaneEntry: NavEntry<T>?,
    override val entries: List<NavEntry<T>>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {
    override val content: @Composable (() -> Unit)
        get() = {
            AppDoublePaneLayout(
                rightContent = if (rightPaneEntry != null) rightPaneEntry::Content else null
            ) {
                leftPaneEntry.Content()
            }
        }
}


class SinglePaneAppSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T> {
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

        return SinglePaneAppScene(
            key = key,
            contentEntry = currentEntry as NavEntry<AppNavDestination>,
            modalEntries = modalEntries as List<NavEntry<AppNavDestination>>,
            activeModalEntry = activeModalEntry,
            entries = entries,
            previousEntries = previousEntries
        )
    }
}

class TwoPaneMaxAppSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T> {
        val currentContentIndex = entries.indexOfLast { isContentDestination(it.contentKey) }
        if (currentContentIndex < 0) error("At least one content entry is required.")
        val currentEntries = entries.takeLast(entries.size - currentContentIndex)
        val leftPaneEntry = entries[currentContentIndex]
        val rightEntry = if (currentEntries.size > 1) currentEntries.last() else null
        val paneCount = if (rightEntry == null) 1 else 2

        val key = "TwoPaneMaxAppScene:$AppBackStackKey:${leftPaneEntry.contentKey}"

        return TwoPaneMaxAppScene(
            activePaneCount = paneCount,
            leftPaneEntry = leftPaneEntry,
            rightPaneEntry = rightEntry,
            entries = entries,
            key = key,
            previousEntries = entries.take(currentContentIndex)
        )
    }
}

private fun isContentDestination(destination: Any) =
    destination is AppNavDestination.ChatList
            || (destination is String && destination.startsWith("$AppBackStackKey:ChatList"))


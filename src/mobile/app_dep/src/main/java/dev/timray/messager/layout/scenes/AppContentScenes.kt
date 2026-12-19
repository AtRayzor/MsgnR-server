package dev.timray.messager.layout.scenes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.components.FullyAuthorized
import dev.timray.messager.layout.WindowSize
import dev.timray.messager.layout.chats.AppDoublePaneLayout
import dev.timray.messager.navigation.keys.AppContentKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.AppSecondaryContentKey
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.GroupMetadataKey


data class SinglePaneAppScene<T : Any>(
    val contentEntry: NavEntry<T>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {

    override val entries = listOf(contentEntry)

    @OptIn(ExperimentalMaterial3Api::class)
    override val content: @Composable (() -> Unit)
        get() = { contentEntry.Content() }
}

data class TwoPaneMaxAppScene<T : Any>(
    private val leftPaneEntry: NavEntry<T>,
    private val rightPaneEntry: NavEntry<T>?,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOfNotNull(leftPaneEntry, rightPaneEntry)

    override val content: @Composable (() -> Unit)
        get() = {
            FullyAuthorized {
                AppDoublePaneLayout(
                    rightContent = {
                        if(rightPaneEntry != null) {
                            rightPaneEntry.Content()
                        }
                        else {
                            Box(modifier = Modifier.fillMaxWidth())
                        }
                    }
                ) {
                    leftPaneEntry.Content()
                }
            }
        }
}

class SinglePaneAppSceneStrategy<T : Any>(private val windowSize: WindowSize) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull()
        val groupKey = currentEntry?.metadata[GroupMetadataKey.key]
        val contentTypeKey = currentEntry?.metadata[ContentTypeMetadataKey.key]

        if (
            windowSize != WindowSize.Compact
            || groupKey !is AppNavEntryGroup.Chats
            || (contentTypeKey !is AppContentKey && contentTypeKey !is AppSecondaryContentKey)
        ) {
            return null
        }

        return SinglePaneAppScene(
            key = currentEntry.contentKey,
            contentEntry = currentEntry,
            previousEntries = entries.dropLast(1),
        )
    }
}

class TwoPaneMaxAppSceneStrategy<T : Any>(private val windowSize: WindowSize) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (windowSize == WindowSize.Compact) {
            return null
        }

        val rightEntries =
            entries.takeLastWhile { it.metadata[ContentTypeMetadataKey.key] is AppSecondaryContentKey }
        val leftEntries = entries.take(entries.size - rightEntries.size)
        val left = leftEntries.lastOrNull() ?: return null
        val right = rightEntries.lastOrNull()


        return TwoPaneMaxAppScene(
            leftPaneEntry = left,
            rightPaneEntry = right,
            key = right?.contentKey ?: left.contentKey,
            previousEntries = leftEntries.dropLast(1) + rightEntries.dropLast(1)
        )
    }
}

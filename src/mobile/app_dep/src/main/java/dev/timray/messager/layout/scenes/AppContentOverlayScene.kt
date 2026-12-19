package dev.timray.messager.layout.scenes

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.layout.WindowSize
import dev.timray.messager.navigation.getGroupKeyOrNull
import dev.timray.messager.navigation.getLayoutKeyOrNull
import dev.timray.messager.navigation.keys.AppContentKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.AppSecondaryContentKey

data class AppContentOverlayScene<T : Any>(
    val topEntry: NavEntry<T>,
    val overlaidEntry: NavEntry<T>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
) : OverlayScene<T> {
    override val overlaidEntries = listOf(overlaidEntry)
    override val entries = listOf(topEntry) + overlaidEntries
    override val content: @Composable (() -> Unit) = {
        topEntry.Content()
    }
}

class AppContentOverlaySceneStrategy<T : Any>(private val windowSize: WindowSize) :
    SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): OverlayScene<T>? {
        if (windowSize != WindowSize.Compact) {
            return null
        }

        val lastEntry = entries.lastOrNull()
        if (
            lastEntry?.getGroupKeyOrNull() !is AppNavEntryGroup
            || lastEntry.getLayoutKeyOrNull() !is AppSecondaryContentKey
        ) {
            return null
        }

        val overlaidEntry = entries.lastOrNull {
            it.getGroupKeyOrNull() is AppNavEntryGroup && it.getLayoutKeyOrNull() is AppContentKey
        } ?: error(
            "Invalid view configuration"
        )

        return AppContentOverlayScene(
            key = lastEntry.contentKey,
            topEntry = lastEntry,
            overlaidEntry = overlaidEntry,
            previousEntries = entries.dropLast(1)
        )
    }
}
package dev.timray.messager.layout.profile

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup

class ProfileAndSettingsScene<T : Any>(
    override val key: Any,
    val contentEntry: NavEntry<T>?,
    val modalEntry: NavEntry<T>?,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val content: @Composable (() -> Unit) = {
        ProfileLayout {
            contentEntry?.Content()

            modalEntry?.Content()
        }
    }
}

class ProfileAndSettingsSceneStrategy<T : Any>() : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T> {
        val lastEntry = entries.lastOrNull()
        val contentEntry =
            entries.lastOrNull { !it.metadata.contains("kind") || it.metadata["kind"] != "dialog" }
        val modalEntry =
            if (lastEntry != null && lastEntry.metadata["kind"] == "dialog") lastEntry
            else null
        val key = AppNavEntryGroup.SettingsNavEntryGroup to (modalEntry?.contentKey
            ?: contentEntry?.contentKey)
        val previous = entries.dropLast(1)

        return ProfileAndSettingsScene(
            key = key,
            contentEntry,
            modalEntry,
            entries,
            previous

        )
    }
}
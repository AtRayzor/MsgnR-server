package dev.timray.messager.layout.scenes

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.DialogContentKey

class AppDialogScene<T : Any>(
    override val key: Any,
    val dialogEntry: NavEntry<T>,
    val onBack: () -> Unit,
    override val overlaidEntries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
) : OverlayScene<T> {
    override val entries: List<NavEntry<T>> = listOf(dialogEntry)
    override val content: @Composable (() -> Unit) = {
        Dialog(onDismissRequest = onBack) {
            dialogEntry.Content()
        }
    }
}

class AppDialogSceneStrategy<T : Any>() : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val lastEntry = entries.last()
        if (lastEntry.metadata[ContentTypeMetadataKey.key] !is DialogContentKey) return null
        val previous = entries.dropLast(1)

        return AppDialogScene(
            key = lastEntry.contentKey,
            dialogEntry = lastEntry,
            overlaidEntries = previous,
            previousEntries = previous,
            onBack = onBack,
        )
    }
}
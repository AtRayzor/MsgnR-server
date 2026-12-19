package dev.timray.messager.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope

class DefaultLayoutSceneDecoratorStrategy<T : Any> : SceneDecoratorStrategy<T> {
    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
        val options = scene.metadata[DefaultSceneDecoratorKey] ?: return scene

        return DefaultLayoutDecoratorScene(
            sceneToDecorate = scene,
            options = options,
            entries = scene.entries,
            key = scene.key,
            previousEntries = scene.previousEntries,
        )
    }

    object DefaultSceneDecoratorKey : NavMetadataKey<DefaultSceneOptions>

    data class DefaultSceneOptions(
        val padding: PaddingValues = PaddingValues(16.dp),
    )

    companion object {
        fun useDefaultLayout() = metadata { put(DefaultSceneDecoratorKey, DefaultSceneOptions()) }

        fun useDefaultLayout(options: DefaultSceneOptions) = metadata { put(DefaultSceneDecoratorKey, DefaultSceneOptions()) }
    }
}

data class DefaultLayoutDecoratorScene<T : Any>(
    val sceneToDecorate: Scene<T>,
    val options: DefaultLayoutSceneDecoratorStrategy.DefaultSceneOptions,
    override val entries: List<NavEntry<T>>,
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val content: @Composable (() -> Unit) = {
        DefaultLayout(modifier = Modifier.applyOptions(options)) {
            sceneToDecorate.content()
        }
    }
}

private fun Modifier.applyOptions(options: DefaultLayoutSceneDecoratorStrategy.DefaultSceneOptions) = padding(options.padding)

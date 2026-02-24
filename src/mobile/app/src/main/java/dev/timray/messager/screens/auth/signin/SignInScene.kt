package dev.timray.messager.screens.auth.signin

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.domains.accounts.SignInStage
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.SignInNavDestination

class SignInScene<T : Any>(
    override val key: Any,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
    val stage: SignInStage
) : Scene<T> {
    override val content: @Composable (() -> Unit)
        get() = {
            SignInLayout(stage) { entries[0].Content() }
        }
}

class SignInSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull() ?: return null
        val destinationKey = currentEntry.contentKey as? SignInNavDestination ?: return null

        val sceneKey = Pair(SignInBackStackKey, destinationKey)

        return SignInScene(
            key = sceneKey,
            entries = listOf(currentEntry),
            previousEntries = entries.dropLast(1),
            stage = destinationKey.stage
        )
    }
}
package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.components.accounts.AuthLayout
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination


class RegistrationScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val currentEntry: NavEntry<T>,
    val stage: RegistrationStage,
) : Scene<T> {


    override val entries: List<NavEntry<T>> = listOf(currentEntry)

    override val content: @Composable (() -> Unit)
        get() = {
            RegistrationLayout(
                stage = stage,
            ) { currentEntry.Content() }
        }
}


class RegistrationSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull() ?: return null
        val destinationKey = currentEntry.contentKey as? RegistrationNavDestination ?: return null
        val sceneKey = Pair(RegistrationBackStackKey, currentEntry.contentKey)

        return RegistrationScene(
            key = sceneKey,
            previousEntries = entries.drop(1),
            currentEntry = currentEntry,
            stage = destinationKey.stage
        )
    }
}

package dev.timray.messager.screens.auth.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import dev.timray.messager.layout.LocalWindowSize
import dev.timray.messager.layout.WindowSize
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.ui.theme.LocalColorScheme


class AuthScene<T : Any>(
    override val key: Any,
    override val entries: List<NavEntry<T>>,
    override val previousEntries: List<NavEntry<T>>,
    val maxLayoutWidth: Dp? = null
) : Scene<T> {
    override val content: @Composable (() -> Unit)
        get() = {
            val modifier =
                if (maxLayoutWidth == null)
                    Modifier
                else Modifier.widthIn(0.dp, maxLayoutWidth)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = LocalColorScheme.current.background),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(modifier = modifier.fillMaxWidth()) {
                    entries[0].Content()
                }
            }
        }
}

class AuthSceneStrategy<T : Any>(private val windowSize: WindowSize) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val currentEntry = entries.lastOrNull() ?: return null
        val sceneKey = Pair(SignInBackStackKey, currentEntry.contentKey)
        val maxLayoutWidth =
            when (windowSize) {
                WindowSize.Compact -> null
                WindowSize.Medium, WindowSize.Expanded -> 600.dp
            }

        return AuthScene(
            key = sceneKey,
            entries = listOf(currentEntry),
            previousEntries = entries.dropLast(1),
            maxLayoutWidth = maxLayoutWidth
        )
    }
}
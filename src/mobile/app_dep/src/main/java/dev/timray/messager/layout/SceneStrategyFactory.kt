package dev.timray.messager.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.layout.scenes.AppDialogSceneStrategy
import dev.timray.messager.layout.scenes.BottomSheetSceneStrategy
import dev.timray.messager.layout.scenes.EmptySceneStrategy
import dev.timray.messager.layout.scenes.SinglePaneAppSceneStrategy
import dev.timray.messager.layout.scenes.TwoPaneMaxAppSceneStrategy
import dev.timray.messager.navigation.keys.AppNavEntryGroup


private val overlayStrategies = listOf<SceneStrategy<NavKey>>(
    BottomSheetSceneStrategy(),
    AppDialogSceneStrategy(),
)

@Composable
fun rememberSceneStrategies(): List<SceneStrategy<NavKey>> {
    val location = LocalNavLocation.currentOrThrow
    val windowSize = LocalWindowSize.current
    val userInfo = LocalFullyAuthorizedUserInfo.current

    return remember(location.groupKey, windowSize, userInfo) {
        val groupSceneStrategies: List<SceneStrategy<NavKey>> = when (location.groupKey) {
            is AppNavEntryGroup.Chats if userInfo == null -> listOf(
                EmptySceneStrategy()
            )

            is AppNavEntryGroup.Chats, AppNavEntryGroup.AddressBookNavEntryGroup ->
                listOf(
                    BottomSheetSceneStrategy(),
                    AppDialogSceneStrategy(),
                    TwoPaneMaxAppSceneStrategy(windowSize),
                    SinglePaneAppSceneStrategy(windowSize),
                )

            else -> listOf(SinglePaneSceneStrategy())
        }

        overlayStrategies + groupSceneStrategies
    }
}
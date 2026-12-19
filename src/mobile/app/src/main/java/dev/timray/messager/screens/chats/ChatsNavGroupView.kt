package dev.timray.messager.screens.chats

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.security.FullyAuthorized
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.LocalNavDisplay
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.components.ChatPermissions
import dev.timray.messager.screens.chats.layout.rememberAdaptiveNavBarSceneDecoratorStrategy
import dev.timray.messager.screens.chats.model.ChatsNavGroupViewModel
import dev.timray.messager.services.state.AppPermission
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class ChatsNavGroupView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry(ChatScreensKey) {
            FullyAuthorized {
                ChatGroupSetup()
                LocalNavDisplay<ChatsGroupKey, ChatsNavGroupViewModel>(
                    ChatsGroupKey,
                    sceneDecoratorStrategies =
                        listOf(
                            rememberAdaptiveNavBarSceneDecoratorStrategy(),
                        ),
                )
            }
        }
    }
}

@Composable
private fun ChatGroupSetup() {
    val viewModel = sharedViewModel<ChatsNavGroupViewModel>(ChatsGroupKey)

    ChatPermissions(loadContacts = { viewModel.addPermission(AppPermission.CONTACTS) })
}

package dev.timray.messager.screens.contacts

import androidx.compose.runtime.key
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.security.FullyAuthorized
import dev.timray.messager.navigation.AddressBookGroupKey
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.LocalNavDisplay
import dev.timray.messager.navigation.sharedAssistedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.chats.layout.rememberAdaptiveNavBarSceneDecoratorStrategy
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class ContactsNavGroupView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry<AddressBookScreensKey> { key ->
            FullyAuthorized {
                LocalNavDisplay<AddressBookGroupKey, AddressBookNavGroupViewModel>(
                    viewModel =
                        sharedAssistedViewModel<
                            AddressBookNavGroupViewModel,
                            AddressBookNavGroupViewModel.Factory,
                        >(
                            AddressBookGroupKey,
                        ) {
                            create(key.initialDestination)
                        },
                    sceneDecoratorStrategies =
                        listOf(
                            rememberAdaptiveNavBarSceneDecoratorStrategy(),
                        ),
                )
            }
        }
    }
}

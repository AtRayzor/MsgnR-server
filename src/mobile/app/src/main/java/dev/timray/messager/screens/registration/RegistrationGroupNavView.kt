package dev.timray.messager.screens.registration

import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.layout.AuthLayout
import dev.timray.messager.model.auth.RegistrationGroupScreenViewModel
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.LocalNavDisplay
import dev.timray.messager.navigation.LocalViewModelStoreOwnerDecorator
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.screens.AppGroupScreenView
import dev.timray.messager.screens.ScreenView
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class RegistrationGroupNavView : AppGroupScreenView {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry(
            RegistrationScreensKey,
            metadata =
                LocalViewModelStoreOwnerDecorator.useStoreKey(RegistrationGroupKey),
        ) {
            AuthLayout {
                LocalNavDisplay<RegistrationGroupKey, RegistrationGroupScreenViewModel>(
                    RegistrationGroupKey,
                )
            }
        }
    }
}

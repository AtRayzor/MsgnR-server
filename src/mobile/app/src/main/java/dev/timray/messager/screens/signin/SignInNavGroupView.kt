package dev.timray.messager.screens.signin

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.layout.AuthLayout
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.LocalNavDisplay
import dev.timray.messager.navigation.LocalViewModelStoreOwnerDecorator
import dev.timray.messager.navigation.SignInGroupKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.signin.model.SignInNavGroupIntent
import dev.timray.messager.screens.signin.model.SignInNavGroupViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class SignInNavGroupView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry(
            SignInScreensKey,
            metadata =
                LocalViewModelStoreOwnerDecorator.useStoreKey(SignInGroupKey),
        ) { key ->
            val viewModel = sharedViewModel<SignInNavGroupViewModel>(SignInGroupKey)
            val errorState by viewModel.errorState.collectAsStateWithLifecycle()

            AuthLayout(errorState = errorState, onErrorDismissed = {
                viewModel.handle(SignInNavGroupIntent.DismissError)
            }) {
                LocalNavDisplay<SignInGroupKey, SignInNavGroupViewModel>(SignInGroupKey)
            }
        }
    }
}

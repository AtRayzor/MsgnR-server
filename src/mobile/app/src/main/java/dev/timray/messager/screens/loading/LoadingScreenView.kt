package dev.timray.messager.screens.loading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.app.LocalAppState
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.LoadingScreenKey
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateLoadingStatus
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class LoadingScreenView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry<LoadingScreenKey> {
            val text =
                when (val appState = LocalAppState.current) {
                    is AppState.Error -> {
                        "The account is in an error state but was not redirected to the error screen."
                    }

                    is AppState.Loading -> {
                        when (val status = appState.status) {
                            is AppStateLoadingStatus.Content -> status.message
                            AppStateLoadingStatus.None -> "The app is stuck in the initial loading state."
                        }
                    }

                    is AppState.Running -> {
                        "The app is done loading but it failed to redirect to the correct screen."
                    }
                }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text)
            }
        }
    }
}

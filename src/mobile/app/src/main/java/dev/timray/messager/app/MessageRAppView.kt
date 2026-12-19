package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.AppViewModelStoreProvider
import dev.timray.messager.navigation.LocalNavDisplay
import dev.timray.messager.navigation.RedirectHandlerNavEntryDecorator
import dev.timray.messager.navigation.sharedViewModel

@Composable
fun MessageRAppView() {
    AppViewModelStoreProvider(AppGroupKey) {
        val mainViewModel = sharedViewModel<MainAppViewModel>(AppGroupKey)
        val appState by mainViewModel.appState.collectAsStateWithLifecycle()

        CompositionLocalProvider(
            LocalMainNavigator provides mainViewModel.navigator,
            LocalAppState provides appState,
            LocalAccountState provides appState.account,
        ) {
            LocalNavDisplay<AppGroupKey, MainAppViewModel>(
                AppGroupKey,
                entryDecorators =
                    listOf(RedirectHandlerNavEntryDecorator()),
            )
        }
    }
}

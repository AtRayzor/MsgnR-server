package dev.timray.messager.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.app.LocalAppState
import dev.timray.messager.layout.DefaultLayoutSceneDecoratorStrategy
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.screens.AppGroupScreenView
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.ui.theme.LocalTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class HomeScreenView : AppGroupScreenView {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry(key = HomeScreensKey, metadata = DefaultLayoutSceneDecoratorStrategy.useDefaultLayout()) {
            val appState = LocalAppState.current
            val theme = LocalTheme.current
            val typography = theme.typography
            val appNavigator = getSharedNavigator(AppGroupKey)

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Text("Home", style = typography.displaySmall.copy(fontWeight = FontWeight.Medium))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(appState::class.simpleName ?: "Unknown")
                    Text(appState.connection::class.simpleName ?: "Unknown")
                    Text(appState.account::class.simpleName ?: "Unknown")
                }

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = {
                        appNavigator.navigate(RegistrationScreensKey)
                    }) {
                        Text("Register")
                    }

                    Button(onClick = {
                        appNavigator.navigate(SignInScreensKey)
                    }) {
                        Text("Sign In")
                    }
                }
            }
        }
    }
}

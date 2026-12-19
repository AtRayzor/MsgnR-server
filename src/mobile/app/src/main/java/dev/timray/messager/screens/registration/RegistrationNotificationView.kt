package dev.timray.messager.screens.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.model.auth.RegistrationGroupScreenViewModel
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<RegistrationGroupKey>>())
class RegistrationNotificationView : RegistrationGroupScreenView {
    override val entryProvider: EntryProviderScope<DestinationNavKey<RegistrationGroupKey>>.() -> Unit = {
        entry(RegistrationScreensKey.NotificationStageKey) { key ->
            val groupViewModel = sharedViewModel<RegistrationGroupScreenViewModel>(key.groupKey)
            val appNavigator = getSharedNavigator(AppGroupKey)
            val state by groupViewModel.state.collectAsStateWithLifecycle()

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Success", style = MaterialTheme.typography.displaySmall)
                    Text("Your account has been registered with email address ${state.email}.  Sign in to complete the onboarding process.")
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            appNavigator.replaceCurrent(SignInScreensKey)
                        },
                    ) {
                        Text("Sign in")
                    }
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            appNavigator.replaceCurrent(HomeScreensKey)
                        },
                    ) {
                        Text("Return home")
                    }
                }
            }
        }
    }
}

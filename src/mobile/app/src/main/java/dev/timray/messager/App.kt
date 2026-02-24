package dev.timray.messager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import dev.timray.messager.layout.SinglePaneWithScaffoldScene
import dev.timray.messager.layout.SinglePaneWithScaffoldSceneStrategy
import dev.timray.messager.screens.accounts.onboarding.onboardingScreen
import dev.timray.messager.screens.accounts.suspended.accountSuspendedScreen
import dev.timray.messager.screens.accounts.verification.accountVerificationScreen
import dev.timray.messager.screens.auth.registration.RegistrationSceneStrategy
import dev.timray.messager.screens.auth.registration.registrationScreens
import dev.timray.messager.screens.auth.signin.signInScreens
import dev.timray.messager.screens.commonScreens
import dev.timray.messager.screens.sections.welcomeScreen

@Composable
fun App(modifier: Modifier = Modifier) {
    val viewModel: MainViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    NavDisplay(
        backStack = state.navigationState.activeBackStack,
        sceneStrategy = SinglePaneWithScaffoldSceneStrategy(),
        onBack = {
            viewModel.navigator.navigate { updateStack { pop() } }
        },
        entryProvider = entryProvider {
            commonScreens()
            welcomeScreen()
            signInScreens()
            registrationScreens()
            onboardingScreen()
            accountSuspendedScreen()
            accountVerificationScreen()
        },
    )
}

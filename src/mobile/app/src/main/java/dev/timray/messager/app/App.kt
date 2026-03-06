package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.timray.messager.layout.AppSceneStrategy
import dev.timray.messager.layout.SinglePaneWithScaffoldSceneStrategy
import dev.timray.messager.layout.rememberSceneStrategy
import dev.timray.messager.screens.accounts.onboarding.onboardingScreen
import dev.timray.messager.screens.accounts.suspended.accountSuspendedScreen
import dev.timray.messager.screens.accounts.verification.accountVerificationScreen
import dev.timray.messager.screens.auth.registration.registrationScreens
import dev.timray.messager.screens.auth.signin.signInScreens
import dev.timray.messager.screens.chats.chatScreens
import dev.timray.messager.screens.commonScreens
import dev.timray.messager.screens.app.contacts.contactsScreen
import dev.timray.messager.screens.sections.welcomeScreen

@Composable
fun App(modifier: Modifier = Modifier) {
    val viewModel: MainViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val navigator = viewModel.navigator


    SharedLocalValuesProvider(
        navigator = navigator,
        navState = state.navigationState,
    ) {
        val entryDecorators =
            rememberLocationSpecificEntryDecorators(
                state.navigationState.currentLocation,
                state.accountState
            ) + rememberSaveableStateHolderNavEntryDecorator() +
                    rememberSharedViewModelStoreNavEntryDecorator()

        NavDisplay(
            backStack = state.navigationState.activeBackStack,
            sceneStrategy = rememberSceneStrategy(),
            entryDecorators = entryDecorators,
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
                chatScreens()
                contactsScreen()
            },
        )
    }
}
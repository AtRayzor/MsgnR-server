package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.timray.messager.layout.rememberSceneStrategies
import dev.timray.messager.navigation.dsl.destinationNavEntryProvider
import dev.timray.messager.screens.accounts.onboarding.onboardingScreen
import dev.timray.messager.screens.accounts.signOutScreen
import dev.timray.messager.screens.auth.registration.registrationScreens
import dev.timray.messager.screens.auth.signin.signInScreens
import dev.timray.messager.screens.chats.chatScreens
import dev.timray.messager.screens.common.commonScreens
import dev.timray.messager.screens.contacts.contactsScreens
import dev.timray.messager.screens.sections.welcomeScreen
import dev.timray.messager.screens.settings.profileAndSettingsScreens
import dev.timray.messager.services.state.AccountState

@Composable
fun App(modifier: Modifier = Modifier) {
    val viewModel: MainViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val navigator = viewModel.navigator
    val accountState = state.accountState
    val userInfo =
        if (accountState is AccountState.ConnectedAuthorized)
            accountState.userInfo
        else null

    SharedLocalValuesProvider(
        userInfo = userInfo,
        navigator = navigator,
        navState = state.navigationState,
    ) {
        val entryDecorators = listOf<NavEntryDecorator<NavKey>>(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberSharedViewModelStoreNavEntryDecorator(),
        )

        NavDisplay(
            backStack = state.navigationState.backStack as List<NavKey>,
            entryDecorators = entryDecorators,
            sceneStrategies = rememberSceneStrategies(),
            onBack = {
                viewModel.navigator.navigate { updateStack { it.dropLast() } }
            },
            entryProvider = destinationNavEntryProvider {
                commonScreens()
                welcomeScreen()
                signInScreens()
                registrationScreens()
                onboardingScreen()
                chatScreens()
                contactsScreens()
                profileAndSettingsScreens()
                signOutScreen()
            },
        )
    }
}
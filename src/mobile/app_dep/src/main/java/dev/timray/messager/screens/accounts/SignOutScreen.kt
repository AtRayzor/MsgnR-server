package dev.timray.messager.screens.accounts

import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.components.common.DataLoadingScreen
import dev.timray.messager.model.account.SignOutViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.AccountNavEntryGroup

fun NavDestinationEntryProviderScope<AccountNavEntryGroup, AccountNavDestinationKey.SignOutNavDestination>.content() {
    entry {
        val viewModel = hiltViewModel<SignOutViewModel>()

        LaunchedEffect(Unit) {
            viewModel.signOut()
        }

        DataLoadingScreen()
    }
}


fun NavDestinationProviderScope.signOutScreen() {
    destination<AccountNavEntryGroup, AccountNavDestinationKey.SignOutNavDestination> { content() }
}
package dev.timray.messager.app

import androidx.compose.runtime.compositionLocalOf
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.compositionLocalOfLocalGroupNavigator
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState

val LocalAppState = compositionLocalOf<AppState> { AppState.Loading() }

val LocalAccountState = compositionLocalOf<AccountState> { AccountState.None }

val LocalAuthorizedAccountState = compositionLocalOf<AccountState.Authorized> { error("The current user is not authorized.") }

val LocalOnboardedUserAccountState =
    compositionLocalOf<AccountState.Onboarded> { error("The current account is not in an onboarded state.") }
val LocalMainNavigator = compositionLocalOfLocalGroupNavigator<AppGroupKey>()

val LocalFullyAuthorizedUserInfo =
    compositionLocalOf<UserInfo.Onboarded> {
        error("The current user is not fully authorized or user info is not available for the current screen.")
    }

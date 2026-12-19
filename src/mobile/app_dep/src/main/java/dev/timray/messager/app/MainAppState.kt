package dev.timray.messager.app

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.services.state.AccountState

data class MainAppState(
    val navigationState: NavigationState = NavigationState,
    val accountState: AccountState = AccountState.None,
    val settingsState: AppSettingsState = AppSettingsState(),
) {
    fun getAuthenticatedAccountState() =
        accountState as? AccountState.ConnectedAuthorized
            ?: error("An unauthorized user tried to access a restricted route.")

    fun getOnboardedUserInfo() =
        getAuthenticatedAccountState().userInfo as? UserInfo.Onboarded
            ?: error(
                "A user tried to access a restricted route having completed the onboarding process",
            )

    fun getOnboardedUserInfoOrNull() =
        (accountState as? AccountState.ConnectedAuthorized)
            ?.userInfo as? UserInfo.Onboarded
}

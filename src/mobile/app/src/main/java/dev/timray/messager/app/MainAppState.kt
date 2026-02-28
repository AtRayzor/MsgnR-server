package dev.timray.messager.app

import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.NavigationState

data class MainAppState(
    val navigationState: NavigationState = NavigationState(),
    val accountState: AccountState = AccountState.SignedOut
) {
    fun getAuthenticatedAccountState() =
        accountState as? AccountState.SignedIn
            ?: error("An unauthorized user tried to access a restricted route.")

    fun getOnboardedUserInfo() =
        getAuthenticatedAccountState().userInfo as? UserInfo.Onboarded
            ?: error(
                "A user tried to access a restricted route having completed the onboarding process"
            )

    fun getOnboardedUserInfoOrNull() =
        (accountState as? AccountState.SignedIn)
            ?.userInfo as? UserInfo.Onboarded
}
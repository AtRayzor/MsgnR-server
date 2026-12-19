package dev.timray.messager.services.account

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.state.AccountState
import kotlinx.coroutines.flow.StateFlow

interface AccountStateProvider {
    val accountStateFlow: StateFlow<AccountState>
    val accountState: AccountState

    fun getAuthorizedAccountState(): AccountState.Authorized

    fun getOnboardedUserInfo(): UserInfo.Onboarded
}

package dev.timray.messager.app

import dev.timray.messager.domains.accounts.UserInfo

sealed class AccountState {
    object SignedOut : AccountState()
    data class SignedIn(val userInfo: UserInfo, val accessToken: String) : AccountState()
}
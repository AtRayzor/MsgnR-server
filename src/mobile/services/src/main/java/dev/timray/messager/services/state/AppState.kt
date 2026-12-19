package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo

sealed interface AppStateLoadingStatus {
    object None : AppStateLoadingStatus

    data class Content(
        val message: String,
    ) : AppStateLoadingStatus
}

sealed interface AppState {
    val account: AccountState
    val connection: ConnectionState

    sealed interface NotError : AppState

    data class Loading(
        override val account: AccountState = AccountState.None,
        override val connection: ConnectionState = ConnectionState.None,
        val status: AppStateLoadingStatus = AppStateLoadingStatus.None,
    ) : NotError

    data class Running(
        override val account: AccountState.Running,
        override val connection: ConnectionState,
    ) : NotError

    data class Error(
        val message: String,
        val previousState: NotError? = null,
    ) : AppState {
        override val account: AccountState
            get() = previousState?.account ?: AccountState.None
        override val connection: ConnectionState
            get() = previousState?.connection ?: ConnectionState.None
    }
}

inline fun AppState.withFullyAuthorizedUserInfo(block: (UserInfo.Onboarded) -> Unit) =
    account.also { account ->
        if (account !is AccountState.Onboarded) {
            return@also
        }
        block(account.userInfo)
    }

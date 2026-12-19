package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo

sealed interface AccountState {
    object None : AccountState

    sealed interface Some : AccountState

    sealed interface Connected : Some

    sealed interface Offline : Some

    data class LoadingInfo(
        override val accountId: String,
        override val resourceId: String,
    ) : Authorized

    sealed interface InfoLoaded :
        Authorized,
        Running {
        val userInfo: UserInfo.Loaded

        data class Onboarded(
            override val userInfo: UserInfo.Onboarded,
            override val accountId: String,
            override val resourceId: String,
        ) : InfoLoaded,
            AccountState.Onboarded

        data class NotOnboarded(
            override val userInfo: UserInfo.NotOnboarded,
            override val accountId: String,
            override val resourceId: String,
        ) : InfoLoaded
    }

    sealed interface Onboarded : InfoLoaded {
        override val userInfo: UserInfo.Onboarded
    }

    sealed interface Running : Some

    sealed interface CanAuthorize : Some

    sealed interface Unauthorized :
        Offline,
        Connected

    object Loading : Unauthorized

    object Anonymous : Unauthorized, Running, CanAuthorize

    object Authorizing : Offline, Connected, CanAuthorize

    sealed interface Authorized : Some {
        val accountId: String
        val resourceId: String
    }

    sealed interface InfoNotFound : Authorized

    sealed class ConnectedAuthorized(
        open val userInfo: UserInfo,
        override val accountId: String,
    ) : Authorized,
        Connected
}

fun UserInfo.Loaded.mapLoaded(accountId: String) =
    when (this) {
        is UserInfo.NotOnboarded -> {
            AccountState.InfoLoaded.NotOnboarded(
                userInfo = this,
                accountId = accountId,
                resourceId = resourceId,
            )
        }

        is UserInfo.Onboarded -> {
            AccountState.InfoLoaded.Onboarded(
                userInfo = this,
                accountId = accountId,
                resourceId = resourceId,
            )
        }
    }

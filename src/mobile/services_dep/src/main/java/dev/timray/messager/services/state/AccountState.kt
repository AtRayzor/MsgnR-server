package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo

sealed interface AccountState {
    object None : AccountState

    sealed interface Some : AccountState

    sealed interface Connected : Some

    sealed interface Offline : Some

    sealed interface Running : Some

    sealed interface Unauthorized :
        Offline,
        Connected

    object Loading : Unauthorized

    object Anonymous : Unauthorized, Running

    object Authorizing : Offline, Connected

    sealed interface Authorized : Some {
        val accountId: String
        val resourceId: String
    }

    sealed interface LoadingInfo : Authorized

    sealed class OfflineAuthorized(
        override val accountId: String,
    ) : Authorized,
        Offline {
        data class LoadingInfo(
            override val accountId: String,
            override val resourceId: String,
        ) : OfflineAuthorized(accountId),
            AccountState.LoadingInfo

        sealed class InfoLoaded(
            open val userInfo: UserInfo.OfflineLoaded,
            override val accountId: String,
        ) : OfflineAuthorized(
                accountId,
            ),
            Running {
            override val resourceId: String
                get() = userInfo.resourceId

            data class NotOnboarded(
                override val userInfo: UserInfo.NotOnboarded.OfflineNotOnboarded,
                override val accountId: String,
            ) : InfoLoaded(userInfo, accountId)

            data class Onboarded(
                override val userInfo: UserInfo.Onboarded,
                override val accountId: String,
            ) : InfoLoaded(userInfo, accountId)
        }
    }

    sealed class ConnectedAuthorized(
        open val userInfo: UserInfo,
        override val accountId: String,
    ) : Authorized,
        Connected {
        data class LoadingInfo(
            override val accountId: String,
            override val resourceId: String,
        ) : ConnectedAuthorized(UserInfo.Loading, accountId),
            AccountState.LoadingInfo

        sealed class InfoLoaded(
            override val userInfo: UserInfo.ConnectedLoaded,
            accountId: String,
        ) : ConnectedAuthorized(
                userInfo,
                accountId,
            ),
            Running {
            override val resourceId: String
                get() = userInfo.resourceId
        }

        data class Onboarded(
            override val userInfo: UserInfo.Onboarded,
            override val accountId: String,
        ) : InfoLoaded(userInfo, accountId)

        data class NotOnboarded(
            override val userInfo: UserInfo.NotOnboarded.ConnectedNotOnboarded,
            override val accountId: String,
        ) : InfoLoaded(userInfo, accountId)
    }
}

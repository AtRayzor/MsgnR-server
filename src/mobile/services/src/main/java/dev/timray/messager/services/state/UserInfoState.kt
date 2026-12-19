package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo

internal sealed interface UserInfoState {
    object CheckingClientId : UserInfoState

    object RegisteringClientId : UserInfoState

    sealed interface WithClientId : UserInfoState {
        val clientId: String
    }

    data class ClientLoaded(
        override val clientId: String,
    ) : WithClientId

    data class InfoNotLoaded(
        override val clientId: String,
    ) : WithClientId

    data class LoadingLocalUserInfo(
        override val clientId: String,
    ) : WithClientId

    data class UserInfoLoaded(
        override val clientId: String,
        val userInfo: UserInfo.Loaded,
    ) : WithClientId

    data class FetchingInitialUserInfo(
        override val clientId: String,
    ) : WithClientId
}

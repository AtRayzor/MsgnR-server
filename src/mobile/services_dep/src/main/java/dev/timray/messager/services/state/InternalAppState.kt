package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo

internal sealed interface InternalAccountState {
    object Start : InternalAccountState

    object InitialLoad : InternalAccountState

    object Unauthorized : InternalAccountState, Emitter

    sealed interface Authorized : InternalAccountState {
        val userInfo: UserInfo
    }

    sealed interface FullyAuthorized : Authorized {
        override val userInfo: UserInfo.Onboarded
    }

    sealed interface PartiallyAuthorized : Authorized {
        override val userInfo: UserInfo.NotOnboarded
    }

    data class Error(
        val message: String,
    ) : InternalAccountState,
        Emitter
}

internal interface Emitter

internal sealed interface OfflineAccountState : InternalAccountState {
    sealed interface Authorized : InternalAccountState.Authorized

    object Loading : OfflineAccountState

    data class FullyAuthorized(
        override val userInfo: UserInfo.Onboarded,
    ) : OfflineAccountState,
        InternalAccountState.FullyAuthorized,
        Authorized,
        Emitter

    data class PartiallyAuthorized(
        override val userInfo: UserInfo.NotOnboarded,
    ) : OfflineAccountState,
        InternalAccountState.PartiallyAuthorized,
        Authorized,
        Emitter
}

sealed interface WithAccessKey {
    val accessKey: AccessKey
}

internal sealed interface ConnectedAccountState : InternalAccountState {
    sealed interface Authorized :
        InternalAccountState.Authorized,
        WithAccessKey {
        fun partialCopy(accessKey: AccessKey): Authorized =
            when (this) {
                is FullyAuthorized -> copy(accessKey = accessKey)
                is PartiallyAuthorized -> copy(accessKey = accessKey)
            }

        companion object
    }

    data class AccessKeyAuthorized(
        override val accessKey: AccessKey,
    ) : ConnectedAccountState,
        WithAccessKey

    data class FullyAuthorized(
        override val userInfo: UserInfo.Onboarded,
        override val accessKey: AccessKey,
    ) : ConnectedAccountState,
        InternalAccountState.FullyAuthorized,
        Authorized,
        Emitter

    data class PartiallyAuthorized(
        override val userInfo: UserInfo.NotOnboarded,
        override val accessKey: AccessKey,
    ) : ConnectedAccountState,
        InternalAccountState.PartiallyAuthorized,
        Authorized,
        Emitter
}

internal sealed interface InternalAppState {
    sealed interface Ok : InternalAppState {
        val accountState: InternalAccountState
    }

    object Start : InternalAppState

    data class Offline(
        override val accountState: OfflineAccountState,
    ) : Ok

    data class Connected(
        override val accountState: ConnectedAccountState,
    ) : Ok

    data class Error(
        val message: String,
    ) : InternalAppState
}

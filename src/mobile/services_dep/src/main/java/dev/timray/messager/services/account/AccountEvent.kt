package dev.timray.messager.services.account

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.statetree.model.Event

sealed interface AccountEvent : Event {
    object AuthenticationFailed : AccountEvent

    object AuthenticationStarted : AccountEvent

    object AuthenticationRevoked : AccountEvent

    data class OnboardingCompleted(
        val info: UserInfo.Onboarded,
    ) : AccountEvent

    data class ConnectedAuthenticationSuccessful(
        val accountId: String,
        val resourceId: String,
    ) : AccountEvent

    data class LocalAuthenticationSuccessful(
        val accountId: String,
        val resourceId: String,
    ) : AccountEvent

    data class OfflineUserInfoLoaded(
        val info: UserInfo.OfflineLoaded,
    ) : AccountEvent

    data class ConnectedUserInfoLoaded(
        val info: UserInfo.ConnectedLoaded,
    ) : AccountEvent

    data class UserOnboarded(
        val info: UserInfo.Onboarded,
    ) : AccountEvent

    object NewUserEmailConfirmed : AccountEvent

    data class ModifiedEmailConfirmed(
        val userInfo: UserInfo.Onboarded,
    ) : AccountEvent

    data class UserSuspended(
        val info: UserInfo.NotOnboarded,
    ) : AccountEvent
}

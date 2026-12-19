package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.events.AppEvent

sealed interface AccountEvent : AppEvent {
    object AuthenticationFailed : AccountEvent

    object CheckingCredentials : AccountEvent

    object AuthenticationRevoked : AccountEvent

    object OnboardingCompleted : AccountEvent

    data class AuthenticationSuccessful(
        val accountId: String,
        val resourceId: String,
    ) : AccountEvent

    object UserInfoNotFound : AccountEvent

    object ClientRegistrationSuccessful : AccountEvent

    object FetchUserInfoSuccessful : AccountEvent

    object FetchUserInfoFailed : AccountEvent

    sealed interface InfoLoaded : AccountEvent {
        val info: UserInfo.Loaded
    }

    data class OfflineUserInfoLoaded(
        override val info: UserInfo.OfflineLoaded,
    ) : InfoLoaded

    data class ConnectedUserInfoLoaded(
        override val info: UserInfo.ConnectedLoaded,
    ) : InfoLoaded

    data class UserOnboarded(
        override val info: UserInfo.Onboarded,
    ) : InfoLoaded

    sealed interface NewUserEmailConfirmationEvent : AccountEvent

    object NewUserEmailConfirmed : NewUserEmailConfirmationEvent

    object NewUserEmailConfirmationFailed : NewUserEmailConfirmationEvent

    data class ModifiedEmailConfirmed(
        override val info: UserInfo.Onboarded,
    ) : InfoLoaded

    data class UserSuspended(
        override val info: UserInfo.NotOnboarded.AccountSuspended,
    ) : InfoLoaded

    object ClientInstallationRegistrationSuccessful : AppEvent
}

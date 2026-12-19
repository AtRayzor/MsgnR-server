package dev.timray.messager.core.accounts

import dev.timray.messager.core.PhotoInfo

sealed interface UserInfo {
    sealed interface Connected : UserInfo

    sealed interface Offline : UserInfo

    object NotFound : UserInfo, Offline

    sealed interface Loaded : UserInfo {
        val email: String
        val resourceId: String
        val accountStatus: AccountStatus
        val emailStatus: EmailStatus
    }

    sealed interface ConnectedLoaded : Loaded

    sealed interface OfflineLoaded : Loaded

    object Loading : Connected, Offline

    sealed interface NotOnboarded : Loaded {
        sealed class NotOnboardedBase(
            override val email: String,
            override val resourceId: String,
            override val accountStatus: AccountStatus,
            override val emailStatus: EmailStatus,
        ) : NotOnboarded

        sealed interface OfflineNotOnboarded :
            NotOnboarded,
            OfflineLoaded

        sealed interface ConnectedNotOnboarded :
            NotOnboarded,
            ConnectedLoaded

        sealed class EmailRequiresVerification(
            email: String,
            resourceId: String,
            accountStatus: AccountStatus,
            emailStatus: EmailStatus,
        ) : NotOnboardedBase(email, resourceId, accountStatus, emailStatus),
            ConnectedNotOnboarded

        data class EmailUnverified(
            override val email: String,
            override val resourceId: String,
        ) : EmailRequiresVerification(
                email,
                resourceId,
                AccountStatus.Created,
                EmailStatus.Unverified,
            )

        data class EmailModified(
            override val email: String,
            override val resourceId: String,
        ) : EmailRequiresVerification(
                email,
                resourceId,
                AccountStatus.Active,
                EmailStatus.Unverified,
            )

        data class AccountSuspended(
            override val email: String,
            override val resourceId: String,
            override val emailStatus: EmailStatus,
        ) : NotOnboardedBase(
                email,
                resourceId,
                AccountStatus.Suspended,
                emailStatus,
            ),
            ConnectedNotOnboarded,
            OfflineNotOnboarded

        data class RequiresOnboarding(
            override val email: String,
            override val resourceId: String,
            override val emailStatus: EmailStatus,
        ) : NotOnboardedBase(
                email,
                resourceId,
                AccountStatus.Created,
                emailStatus,
            ),
            ConnectedNotOnboarded,
            OfflineNotOnboarded
    }

    data class Onboarded(
        val localId: String,
        val displayName: String,
        override val email: String,
        override val resourceId: String,
        val profileId: String,
        val avatarPhoto: PhotoInfo? = null,
        val fallbackColor: String,
        override val accountStatus: AccountStatus,
        override val emailStatus: EmailStatus,
    ) : ConnectedLoaded,
        OfflineLoaded
}

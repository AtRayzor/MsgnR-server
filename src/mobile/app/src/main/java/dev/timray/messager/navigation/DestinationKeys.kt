package dev.timray.messager.navigation

import kotlinx.serialization.Serializable

sealed interface PublicKey

sealed interface SecureKey

@Serializable
data class LoadingScreenKey(
    val returnDestination: DestinationNavKey<AppGroupKey>? = null,
) : DestinationNavKey<AppGroupKey> {
    override val groupKey = AppGroupKey
}

@Serializable
object HomeScreensKey : DestinationNavKey<AppGroupKey>, PublicKey {
    override val groupKey = AppGroupKey
}

@Serializable
object SignInScreensKey : GroupDestinationNavKey<AppGroupKey, SignInGroupKey>, PublicKey {
    override val hostedGroup = SignInGroupKey
    override val groupKey = AppGroupKey

    @Serializable
    object IdentityStageKey : DestinationNavKey<SignInGroupKey> {
        override val groupKey = SignInGroupKey
    }

    @Serializable
    object CredentialsStageKey : DestinationNavKey<SignInGroupKey> {
        override val groupKey = SignInGroupKey
    }

    @Serializable
    object ConfirmationStageKey : DestinationNavKey<SignInGroupKey> {
        override val groupKey = SignInGroupKey
    }
}

object SignOutScreenKey : DestinationNavKey<AppGroupKey> {
    override val groupKey = AppGroupKey
}

@Serializable
object RegistrationScreensKey :
    GroupDestinationNavKey<AppGroupKey, RegistrationGroupKey>, PublicKey {
    override val groupKey = AppGroupKey
    override val hostedGroup = RegistrationGroupKey

    @Serializable
    object IdentityStageKey : DestinationNavKey<RegistrationGroupKey> {
        override val groupKey = RegistrationGroupKey
    }

    @Serializable
    object CredentialsStageKey : DestinationNavKey<RegistrationGroupKey> {
        override val groupKey = RegistrationGroupKey
    }

    @Serializable
    object EmailVerification : DestinationNavKey<RegistrationGroupKey> {
        override val groupKey = RegistrationGroupKey
    }

    @Serializable
    object NotificationStageKey : DestinationNavKey<RegistrationGroupKey> {
        override val groupKey = RegistrationGroupKey
    }
}

object AccountSuspendedScreenKey : DestinationNavKey<AppGroupKey> {
    override val groupKey = AppGroupKey
}

@Serializable
data class EmailVerificationScreenKey(
    val email: String? = null,
    val returnKey: DestinationNavKey<AppGroupKey>? = null,
) : DestinationNavKey<AppGroupKey> {
    override val groupKey = AppGroupKey
}

@Serializable
object AccountOnboardingScreensKey :
    GroupDestinationNavKey<AppGroupKey, AccountOnboardingGroupKey> {
    override val groupKey = AppGroupKey
    override val hostedGroup = AccountOnboardingGroupKey
}

@Serializable
object ChatScreensKey : GroupDestinationNavKey<AppGroupKey, ChatsGroupKey>, SecureKey {
    override val groupKey = AppGroupKey
    override val hostedGroup = ChatsGroupKey

    object ChatListScreenKey : DestinationNavKey<ChatsGroupKey> {
        override val groupKey = ChatsGroupKey
    }

    data class ActiveChat(
        val id: String,
    ) : DestinationNavKey<ChatsGroupKey> {
        override val groupKey = ChatsGroupKey
    }

    data class EmojiDrawer(
        val chatId: String,
    ) : DestinationNavKey<ChatsGroupKey> {
        override val groupKey = ChatsGroupKey
    }

    data class CreateChat(
        val groupName: String?,
        val initialMemberIds: List<String>,
    ) : DestinationNavKey<ChatsGroupKey> {
        override val groupKey = ChatsGroupKey
    }

    object NewChat : DestinationNavKey<ChatsGroupKey> {
        override val groupKey = ChatsGroupKey
    }

    object NewGroupChat : DestinationNavKey<ChatsGroupKey>, SecureKey {
        override val groupKey = ChatsGroupKey
    }
}

data class AddressBookScreensKey(
    override val initialDestination: DestinationNavKey<AddressBookGroupKey>? = null,
) : InitializableDestinationNavKey<AppGroupKey, AddressBookGroupKey>,
    SecureKey {
    companion object {
        fun default(): AddressBookScreensKey = AddressBookScreensKey()

        fun contactsScreen(): AddressBookScreensKey = AddressBookScreensKey(Contacts)

        fun contactsSearchScreen(): AddressBookScreensKey = AddressBookScreensKey(ContactSearch)
    }

    override val hostedGroup = AddressBookGroupKey
    override val groupKey = AppGroupKey

    object ContactSearch : DestinationNavKey<AddressBookGroupKey> {
        override val groupKey = AddressBookGroupKey
    }

    object Contacts : DestinationNavKey<AddressBookGroupKey> {
        override val groupKey = AddressBookGroupKey
    }
}

@Serializable
object ErrorScreenKey : DestinationNavKey<AppGroupKey> {
    override val groupKey = AppGroupKey
}

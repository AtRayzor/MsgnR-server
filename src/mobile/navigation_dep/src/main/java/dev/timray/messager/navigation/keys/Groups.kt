package dev.timray.messager.navigation.keys

import kotlinx.serialization.Serializable

object CommonNavEntryGroup : NavEntryGroupKey

@Serializable
object FrontNavEntryGroup : NavEntryGroupKey

sealed interface SecureNavEntryGroup : NavEntryGroupKey {
    companion object : SecureNavEntryGroup
}

sealed interface FullySecureNavEntryGroup : SecureNavEntryGroup {
    companion object : FullySecureNavEntryGroup
}

interface PublicNavEntryGroup : NavEntryGroupKey {
    companion object : PublicNavEntryGroup
}

sealed interface AuthNavEntryGroup : PublicNavEntryGroup {
    @Serializable
    object SignInNavEntryGroup : AuthNavEntryGroup

    @Serializable
    object RegistrationNavEntryGroup : AuthNavEntryGroup
}

sealed interface AppNavEntryGroup : FullySecureNavEntryGroup {
    @Serializable
    object Chats : AppNavEntryGroup

    @Serializable
    object SettingsNavEntryGroup : AppNavEntryGroup

    @Serializable
    object AddressBookNavEntryGroup : AppNavEntryGroup
}

@Serializable
object AccountNavEntryGroup : SecureNavEntryGroup

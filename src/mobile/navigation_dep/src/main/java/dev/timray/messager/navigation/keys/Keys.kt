package dev.timray.messager.navigation.keys

import androidx.compose.ui.graphics.vector.ImageVector
import dev.timray.messager.core.accounts.RegistrationStage
import dev.timray.messager.core.accounts.SignInStage
import dev.timray.messager.utils.NotificationSeverity
import kotlinx.serialization.Serializable

sealed class CommonNavDestinationKey : NavDestinationKey<CommonNavEntryGroup>(CommonNavEntryGroup) {
    @Serializable
    object Loading : CommonNavDestinationKey()

    @Serializable
    data class Notification(
        val severity: NotificationSeverity,
        val headline: String,
        val supportingText: String? = null,
        val icon: ImageVector? = null,
        val showCancelBtn: Boolean = false,
        val buttonText: String = "Close",
    ) : CommonNavDestinationKey()
}

@Serializable
object FallbackDestinationKey : NavDestinationKey<CommonNavEntryGroup>(CommonNavEntryGroup)

sealed class FrontNavDestination : NavDestinationKey<FrontNavEntryGroup>(FrontNavEntryGroup)

@Serializable
object LandingScreenDestinationKey : FrontNavDestination()

sealed class AuthNavDestinationKey<out G : AuthNavEntryGroup>(
    final override val group: G,
) : NavDestinationKey<G>(group)

sealed class SignInNavDestinationKey(
    val stage: SignInStage,
) : AuthNavDestinationKey<AuthNavEntryGroup.SignInNavEntryGroup>(AuthNavEntryGroup.SignInNavEntryGroup) {
    @Serializable
    object Identity : SignInNavDestinationKey(SignInStage.Identity)

    @Serializable
    object Password : SignInNavDestinationKey(SignInStage.Password)

    companion object {
        fun factory(stage: SignInStage): SignInNavDestinationKey =
            when (stage) {
                SignInStage.Identity -> Identity
                SignInStage.Password -> Password
            }
    }
}

sealed class RegistrationNavDestinationKey(
    val stage: RegistrationStage,
) : AuthNavDestinationKey<AuthNavEntryGroup.RegistrationNavEntryGroup>(AuthNavEntryGroup.RegistrationNavEntryGroup) {
    @Serializable
    object Identity : RegistrationNavDestinationKey(RegistrationStage.Identity)

    @Serializable
    object Password : RegistrationNavDestinationKey(RegistrationStage.Password)

    @Serializable
    object Verification : RegistrationNavDestinationKey(RegistrationStage.Verification)

    @Serializable
    object Notification : RegistrationNavDestinationKey(RegistrationStage.Notification)

    companion object {
        fun factory(stage: RegistrationStage) =
            when (stage) {
                RegistrationStage.Identity -> Identity
                RegistrationStage.Password -> Password
                RegistrationStage.Verification -> Verification
                RegistrationStage.Notification -> Notification
            }
    }
}

sealed class AddressBookNavDestinationKey :
    NavDestinationKey<AppNavEntryGroup.AddressBookNavEntryGroup>(
        AppNavEntryGroup.AddressBookNavEntryGroup,
    ) {
    @Serializable
    object ContactsViewDestination : AddressBookNavDestinationKey()

    @Serializable
    object ContactsSearch : AddressBookNavDestinationKey()
}

sealed class ChatNavDestinationKey :
    NavDestinationKey<AppNavEntryGroup.Chats>(
        AppNavEntryGroup.Chats,
    ) {
    @Serializable
    data class ChatList(
        val userResourceId: String,
    ) : ChatNavDestinationKey()

    @Serializable
    data class ActiveChat(
        val id: String? = null,
        val targetId: String? = null,
        val groupId: String? = null,
        val groupName: String? = null,
        val targetUserName: String? = null,
    ) : ChatNavDestinationKey()

    @Serializable
    data class ActiveChatCamera(
        val activeChat: ActiveChat,
    ) : ChatNavDestinationKey()

    @Serializable
    data class EmojiSelectorDrawer(
        val activeChatKey: ActiveChat,
    ) : ChatNavDestinationKey()

    @Serializable
    object NewChat : ChatNavDestinationKey()

    @Serializable
    object NewGroupChat : ChatNavDestinationKey()

    @Serializable
    object Menu : ChatNavDestinationKey()

    @Serializable
    data class MessageActionsMenuKey(
        val messageId: String,
        val activeChatKey: ActiveChat,
    ) : ChatNavDestinationKey()
}

sealed class AccountNavDestinationKey : NavDestinationKey<AccountNavEntryGroup>(AccountNavEntryGroup) {
    @Serializable
    object OnboardingNavDestination : AccountNavDestinationKey()

    @Serializable
    object AccountSuspendedNavDestination : AccountNavDestinationKey()

    @Serializable
    object AccountVerificationNavDestination : AccountNavDestinationKey()

    @Serializable
    object SignOutNavDestination : AccountNavDestinationKey()
}

sealed class SettingsNavDestinationKey :
    NavDestinationKey<AppNavEntryGroup.SettingsNavEntryGroup>(AppNavEntryGroup.SettingsNavEntryGroup) {
    @Serializable
    object Settings : SettingsNavDestinationKey()

    @Serializable
    object SetTheme : SettingsNavDestinationKey()

    @Serializable
    object Profile : SettingsNavDestinationKey()

    @Serializable
    object ChangePassword : SettingsNavDestinationKey()

    @Serializable
    object ChangeEmail : SettingsNavDestinationKey()

    @Serializable
    object NameChange : SettingsNavDestinationKey()

    @Serializable
    object ChangePhoneNumber : SettingsNavDestinationKey()

    @Serializable
    object UploadAvatar : SettingsNavDestinationKey()
}

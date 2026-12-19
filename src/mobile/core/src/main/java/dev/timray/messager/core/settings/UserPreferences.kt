package dev.timray.messager.core.settings

import kotlinx.serialization.Serializable

@Serializable
data class NotificationsPreferences(
    val messageNotificationsEnabled: Boolean = true,
    val groupNotificationsEnabled: Boolean = true,
)

@Serializable
data class AppearancePreferences(
    val colorMode: SelectedColorMode = SelectedColorMode.System,
)

@Serializable
data class PrivacySettings(
    val blockedAccountIds: List<String> = listOf(),
)

@Serializable
data class UserPreferences(
    val appearance: AppearancePreferences = AppearancePreferences(),
    val notificationsPreferences: NotificationsPreferences = NotificationsPreferences(),
    val privacySettings: PrivacySettings = PrivacySettings(),
)

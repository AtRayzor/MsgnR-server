package dev.timray.messager.services

import dev.timray.messager.core.settings.AppearancePreferences
import dev.timray.messager.core.settings.NotificationsPreferences
import dev.timray.messager.core.settings.UserPreferences
import kotlinx.coroutines.flow.StateFlow

interface PreferencesManager {
    val preferences: StateFlow<UserPreferences>

    fun updateNotificationPreferences(notificationsPreferences: NotificationsPreferences)

    fun updateAppearance(appearancePreferences: AppearancePreferences)

    fun blockAccount(accountId: String)

    fun unblockAccount(accountId: String)
}

/*@Singleton
class PreferencesManagerImpl
    @Inject
    constructor(
        private val repository: RemoteAccountRepository,
    ) : PreferencesManager {
        private val scope = CoroutineScope(Dispatchers.Default)
        override val preferences: StateFlow<UserPreferences>
            field = MutableStateFlow(UserPreferences())

        override fun updateNotificationPreferences(notificationsPreferences: NotificationsPreferences) {
            scope.launch {
                submitPreferences(preferences.value.copy(notificationsPreferences = notificationsPreferences))
            }
        }

        override fun updateAppearance(appearancePreferences: AppearancePreferences) {
            scope.launch {
                submitPreferences(preferences.value.copy(appearance = appearancePreferences))
            }
        }

        override fun blockAccount(accountId: String) {
            val privacySettings =
                preferences.value.privacySettings.let {
                    val updatedBlockList = it.blockedAccountIds + accountId
                    it.copy(blockedAccountIds = updatedBlockList)
                }

            scope.launch {
                submitPreferences(preferences.value.copy(privacySettings = privacySettings))
            }
        }

        override fun unblockAccount(accountId: String) {
            val privacySettings =
                preferences.value.privacySettings.let { currentSettings ->
                    val updatedBlockList = currentSettings.blockedAccountIds.filter { it != accountId }
                    currentSettings.copy(blockedAccountIds = updatedBlockList)
                }

            scope.launch {
                submitPreferences(preferences.value.copy(privacySettings = privacySettings))
            }
        }

        private suspend fun submitPreferences(updatedPreferences: UserPreferences) {
            val dto = StorePreferencesCommandDto(preferences = updatedPreferences)

            val response =
                repository.storePreferences(
                    dto = dto,
                )

            when (response) {
                is RepositoryResponse.Error<*, RepositoryError> -> {}

                is RepositoryResponse.Success<*, *> -> {
                    fetchPreferences()
                }
            }
        }

        private suspend fun fetchPreferences() {
            val response =
                repository.queryPreferences()

            when (response) {
                is RepositoryResponse.Error<*, RepositoryError> -> {
                    Log.e(
                        "SettingsServiceImpl",
                        "An error occurred while trying to fetch the account preferences",
                    )
                }

                is RepositoryResponse.Success<AccountPreferencesQueryResponseDto, *> -> {
                    preferences.update { response.data.preferences }
                }
            }
        }
    }*/

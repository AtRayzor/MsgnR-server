package dev.timray.messager.services.local

import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.Inject

@Inject
class LocalUserIdProvider(
    private val appStateProvider: AppStateProvider,
) {
    val userIdOrNull: String?
        get() = getUserIdOrNull()

    val userId: String
        get() =
            getUserIdOrNull()
                ?: error(
                    "The user is either not fully authorized or their account has not yet" +
                        " been stored locally.",
                )

    @JvmName("getUserIdOrNullImpl")
    private fun getUserIdOrNull() =
        appStateProvider.state.account.let { accountState ->
            when (accountState) {
                is AccountState.Onboarded -> accountState.userInfo.localId
                else -> null
            }
        }
}

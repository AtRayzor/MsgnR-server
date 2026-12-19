package dev.timray.messager.app

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.ChatNavDestinationKey.ChatList
import dev.timray.messager.navigation.keys.CommonNavEntryGroup
import dev.timray.messager.navigation.keys.FrontNavEntryGroup
import dev.timray.messager.navigation.keys.LandingScreenDestinationKey
import dev.timray.messager.navigation.keys.NavDestinationKey
import dev.timray.messager.navigation.keys.PublicNavEntryGroup
import dev.timray.messager.navigation.keys.SecureNavEntryGroup
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.state.AccountState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

interface AppStateProvider {
    val appStateFlow: Flow<MainAppState>
}

@Singleton
class AppRedirectService
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        val navigator: Navigator,
        accountStateProvider: AccountStateProvider,
    ) {
        private var listenerJob: Job? = null
        private val startLocationKeyFlow: Flow<NavDestinationKey<*>> =
            accountStateProvider.accountStateFlow
                .filterIsInstance<AccountState.Running>()
                .map { state -> mapToDestination(state) }

        fun start() {
            if (listenerJob != null) {
                return
            }

            listenerJob = coroutineScope.launch { listenToFlow() }
        }

        fun stop() {
            listenerJob?.cancel()
        }

        private suspend fun listenToFlow() {
            startLocationKeyFlow.collect { destinationKey ->
                navigator.setStartLocation(destinationKey)
                navigator.disallowRoutes {
                    when (destinationKey.group) {
                        is PublicNavEntryGroup, FrontNavEntryGroup -> listOf(SecureNavEntryGroup)
                        is SecureNavEntryGroup -> listOf(PublicNavEntryGroup, FrontNavEntryGroup)
                        is CommonNavEntryGroup -> emptyList()
                    }
                }
            }
        }

        private fun mapToDestination(accountState: AccountState.Running): NavDestinationKey<*> =
            when (accountState) {
                is AccountState.ConnectedAuthorized.NotOnboarded -> {
                    when (accountState.userInfo) {
                        is UserInfo.NotOnboarded.AccountSuspended -> {
                            AccountNavDestinationKey.AccountSuspendedNavDestination
                        }

                        is UserInfo.NotOnboarded.EmailUnverified, is UserInfo.NotOnboarded.EmailModified -> {
                            AccountNavDestinationKey.AccountVerificationNavDestination
                        }

                        is UserInfo.NotOnboarded.RequiresOnboarding -> {
                            AccountNavDestinationKey.OnboardingNavDestination
                        }
                    }
                }

                is AccountState.ConnectedAuthorized.Onboarded -> {
                    ChatList(accountState.userInfo.resourceId)
                }

                AccountState.Anonymous -> {
                    LandingScreenDestinationKey
                }

                is AccountState.OfflineAuthorized.InfoLoaded -> {
                    ChatList(accountState.userInfo.resourceId)
                }
            }
    }

package dev.timray.messager.app

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.navigation.AccountOnboardingScreensKey
import dev.timray.messager.navigation.AccountSuspendedScreenKey
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.EmailVerificationScreenKey
import dev.timray.messager.navigation.ErrorScreenKey
import dev.timray.messager.navigation.GroupNavigationState
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.LoadingScreenKey
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Qualifier
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppGroupNavigator

@AppGroupNavigator
@SingleIn(ViewModelScope::class)
@ContributesBinding(ViewModelScope::class, binding = binding<Navigator<AppGroupKey>>())
class MainAppNavigator(
    appStateProvider: AppStateProvider,
) : Navigator<AppGroupKey>(
        initialStateFactory = {
            val key: DestinationNavKey<AppGroupKey> =
                when (val state = appStateProvider.state) {
                    is AppState.Error -> {
                        ErrorScreenKey
                    }

                    is AppState.Loading -> {
                        LoadingScreenKey()
                    }

                    is AppState.Running -> {
                        when (state.account) {
                            AccountState.Anonymous -> {
                                HomeScreensKey
                            }

                            is AccountState.InfoLoaded.NotOnboarded -> {
                                when (
                                    val info =
                                        (state.account as AccountState.InfoLoaded.NotOnboarded)
                                            .userInfo
                                ) {
                                    is UserInfo.NotOnboarded.AccountSuspended -> {
                                        AccountSuspendedScreenKey
                                    }

                                    is UserInfo.NotOnboarded.EmailModified, is UserInfo.NotOnboarded.EmailUnverified -> {
                                        EmailVerificationScreenKey(email = info.email)
                                    }

                                    is UserInfo.NotOnboarded.RequiresOnboarding -> {
                                        AccountOnboardingScreensKey
                                    }
                                }
                            }

                            is AccountState.InfoLoaded.Onboarded -> {
                                ChatScreensKey
                            }
                        }
                    }
                }

            GroupNavigationState(
                groupKey = AppGroupKey,
                backstack = listOf(key),
                activeNavKey = key,
            )
        },
    )

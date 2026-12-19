package dev.timray.messager.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntryDecorator
import dev.timray.messager.app.LocalAppState
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.RedirectTarget
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState

class RedirectHandlerNavEntryDecorator<T : Any> :
    NavEntryDecorator<T>(
        decorate = { entry ->
            entry.Content()
            HandleRedirects()
        },
    )

@Composable
fun HandleRedirects() {
    val target = rememberRedirectTarget()
    val mainNavigator = getSharedNavigator(AppGroupKey)
    val owner = LocalLifecycleOwner.current
    val lifecycleState by owner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()

    LaunchedEffect(target) {
        if (!lifecycleState.isAtLeast(Lifecycle.State.STARTED)) {
            return@LaunchedEffect
        }

        val targetKey =
            when (target) {
                RedirectTarget.AUTHORIZED_DEFAULT_SCREEN -> ChatScreensKey
                RedirectTarget.UNAUTHORIZED_DEFAULT_SCREEN -> HomeScreensKey
                RedirectTarget.ACCOUNT_SUSPENDED_SCREEN -> AccountSuspendedScreenKey
                RedirectTarget.EMAIL_VALIDATION_SCREEN -> EmailVerificationScreenKey()
                RedirectTarget.ONBOARDING_SCREEN -> AccountOnboardingScreensKey
                RedirectTarget.OFFLINE_NOT_ONBOARDED_SCREEN -> ErrorScreenKey
                RedirectTarget.ERROR_SCREEN -> ErrorScreenKey
                RedirectTarget.LOADING_SCREEN -> LoadingScreenKey()
                RedirectTarget.NONE -> null
            } ?: return@LaunchedEffect

        mainNavigator.replaceCurrent(targetKey)
    }
}

@Composable
fun rememberRedirectTarget(): RedirectTarget {
    val appState = LocalAppState.current
    val navigator = getSharedNavigator(AppGroupKey)
    val navState by navigator.navigationStateFlow.collectAsStateWithLifecycle()

    val target by remember(appState, navState) {
        derivedStateOf {
            val activeKey = navState.activeNavKey

            when (appState) {
                is AppState.Error -> {
                    RedirectTarget.ERROR_SCREEN
                }

                is AppState.Loading -> {
                    RedirectTarget.NONE
                }

                is AppState.Running -> {
                    if (activeKey is SignOutScreenKey) {
                        return@derivedStateOf RedirectTarget.NONE
                    }

                    when (val account = appState.account) {
                        AccountState.Anonymous if activeKey !is PublicKey -> {
                            RedirectTarget.UNAUTHORIZED_DEFAULT_SCREEN
                        }

                        is AccountState.InfoLoaded -> {
                            when (account.userInfo) {
                                is UserInfo.NotOnboarded.AccountSuspended -> {
                                    RedirectTarget.ACCOUNT_SUSPENDED_SCREEN
                                }

                                is UserInfo.NotOnboarded.EmailModified, is UserInfo.NotOnboarded.EmailUnverified -> {
                                    RedirectTarget.EMAIL_VALIDATION_SCREEN
                                }

                                is UserInfo.NotOnboarded.RequiresOnboarding -> {
                                    RedirectTarget.ONBOARDING_SCREEN
                                }

                                is UserInfo.Onboarded if activeKey !is SecureKey -> {
                                    RedirectTarget.AUTHORIZED_DEFAULT_SCREEN
                                }

                                else -> {
                                    RedirectTarget.NONE
                                }
                            }
                        }

                        else -> {
                            RedirectTarget.NONE
                        }
                    }
                }
            }
        }
    }

    return target
}

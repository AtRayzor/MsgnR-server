package dev.timray.messager.components.security

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.timray.messager.app.LocalAppState
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.services.state.AccountState

@Composable
fun FullyAuthorized(content: @Composable () -> Unit) {
    LocalAppState
        .current
        .account
        .let { accountState ->
            if (accountState is AccountState.Onboarded) {
                CompositionLocalProvider(
                    LocalFullyAuthorizedUserInfo provides accountState.userInfo,
                ) {
                    content()
                }
            }
        }

    AuthorizationRequired<AccountState.Onboarded>()
}

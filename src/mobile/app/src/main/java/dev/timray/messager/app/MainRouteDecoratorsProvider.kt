package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.Location


@Composable
fun rememberLocationSpecificEntryDecorators(
    currentLocation: Location<*, *>,
    accountState: AccountState
): List<NavEntryDecorator<NavKey>> =
    remember(currentLocation, accountState) {
        when (currentLocation.backStackKey) {
            AppBackStackKey -> {
                if (accountState is AccountState.SignedIn
                    && accountState.userInfo is UserInfo.Onboarded
                )
                    listOf(LocalUserInfoDecorator()) else listOf()
            }

            else -> listOf()
        }
    }
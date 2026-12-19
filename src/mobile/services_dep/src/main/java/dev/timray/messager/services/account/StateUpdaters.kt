package dev.timray.messager.services.account

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.connection.ConnectionState
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState

fun AccountState.OfflineAuthorized.LoadingInfo.setInfo(userInfo: UserInfo.OfflineLoaded) =
    when (userInfo) {
        is UserInfo.Onboarded -> {
            AccountState.OfflineAuthorized.InfoLoaded.Onboarded(userInfo = userInfo, accountId = accountId)
        }

        is UserInfo.NotOnboarded.OfflineNotOnboarded -> {
            AccountState.OfflineAuthorized.InfoLoaded.NotOnboarded(userInfo = userInfo, accountId = accountId)
        }
    }

fun AccountState.ConnectedAuthorized.LoadingInfo.setInfo(userInfo: UserInfo.ConnectedLoaded) =
    when (userInfo) {
        is UserInfo.Onboarded -> {
            AccountState.ConnectedAuthorized.Onboarded(accountId = accountId, userInfo = userInfo)
        }

        is UserInfo.NotOnboarded.ConnectedNotOnboarded -> {
            AccountState.ConnectedAuthorized.NotOnboarded(accountId = accountId, userInfo = userInfo)
        }
    }

fun AppState.trySetAsConnected() =
    when (this) {
        is AppState.Error -> this
        is AppState.Loading -> copy(connection = ConnectionState.ServerAvailable)
        is AppState.Running -> copy(connection = ConnectionState.ServerAvailable)
    }

fun AppState.trySetAsDisconnected() =
    when (this) {
        is AppState.Error -> this
        is AppState.Loading -> copy(connection = ConnectionState.Disconnected)
        is AppState.Running -> copy(connection = ConnectionState.Disconnected)
    }

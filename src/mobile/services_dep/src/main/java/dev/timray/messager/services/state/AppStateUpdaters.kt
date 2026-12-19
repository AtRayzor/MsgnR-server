package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.account.setInfo
import dev.timray.messager.services.connection.ConnectionState

fun AppState.Loading.setAsLoaded(userInfo: UserInfo.Loaded): AppState? =
    when (val conn = connection) {
        ConnectionState.ServerAvailable
        if userInfo is UserInfo.ConnectedLoaded && account is AccountState.ConnectedAuthorized.LoadingInfo -> {
            AppState.Running(
                account = account.setInfo(userInfo),
                connection = connection as ConnectionState.ServerAvailable,
            )
        }

        ConnectionState.Disconnected if userInfo is UserInfo.OfflineLoaded && account is AccountState.OfflineAuthorized.LoadingInfo -> {
            AppState.Running(
                account = account.setInfo(userInfo),
                connection = connection as ConnectionState.Disconnected,
            )
        }

        else -> {
            null
        }
    }

package dev.timray.messager.services.account

import kotlinx.coroutines.flow.Flow

interface AccountEventSource {
    val eventFlow: Flow<AccountEvent>
}

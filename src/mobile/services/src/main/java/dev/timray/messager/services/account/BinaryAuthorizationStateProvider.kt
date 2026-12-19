package dev.timray.messager.services.account

import kotlinx.coroutines.flow.Flow

interface BinaryAuthorizationStateProvider {
    val binaryAuthorizationStateFlow: Flow<BinaryAuthorizationState>
    val binaryAuthorizationState: BinaryAuthorizationState
}

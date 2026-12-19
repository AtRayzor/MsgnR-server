package dev.timray.messager.services.local.data.installation

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

interface ClientIdStore {
    val nullableIdFlow: Flow<String?>
    val idFlow: Flow<String>
    val clientId: String
    val isLoaded: Boolean
}

suspend fun ClientIdStore.runOnClientId(block: suspend (String) -> Unit) = block(idFlow.first())

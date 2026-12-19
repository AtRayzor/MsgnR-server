package dev.timray.messager.services.account

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface RemoteUserIds {
    object None : RemoteUserIds

    data class Content(
        val resourceId: String,
    ) : RemoteUserIds
}

interface UserIdsProvider {
    val remoteFlow: Flow<RemoteUserIds>
    val remote: RemoteUserIds
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class UserIdsProviderImpl(
    appStateProvider: AppStateProvider,
    @AppCoroutineScope private val scope: CoroutineScope,
) : UserIdsProvider {
    private val userIdsFlow =
        appStateProvider
            .stateFlow
            .map { state ->

                when (val account = state.account) {
                    is AccountState.Authorized -> RemoteUserIds.Content(account.resourceId)
                    else -> RemoteUserIds.None
                }
            }.stateIn(scope, started = SharingStarted.Lazily, RemoteUserIds.None)

    override val remoteFlow: Flow<RemoteUserIds> = userIdsFlow

    override val remote: RemoteUserIds
        get() = userIdsFlow.value
}

fun UserIdsProvider.getResourceIdOrNull() =
    when (val current = remote) {
        is RemoteUserIds.Content -> current.resourceId
        RemoteUserIds.None -> null
    }

fun UserIdsProvider.getResourceId() =
    getResourceIdOrNull() ?: error("The current remote resource id is not found.")

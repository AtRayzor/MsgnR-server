package dev.timray.messager.services.sync

import android.util.Log
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.local.data.repositories.LocalSyncRepository
import dev.timray.messager.services.remote.data.dtos.BulkQueryDto
import dev.timray.messager.services.remote.data.repositories.RemoteConversationRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<DownloadSynchronizer>())
class DownloadGroupMembersSynchronizer(
    private val localSyncRepository: LocalSyncRepository,
    private val remoteRepository: RemoteConversationRepository,
    private val localRepository: LocalConversationRepository,
) : DownloadSynchronizer {
    override val order: Int = 1

    override suspend fun execute() {
        val lastRemoteSyncTime =
            localSyncRepository.queryLastRemoteSourcedSyncTime(SyncEntityType.CHAT) ?: 0

        when (
            val result =
                remoteRepository.bulkQueryGroupMembers(
                    BulkQueryDto.ByDelta(lastRemoteSyncTime),
                )
        ) {
            is RepositoryResponse.Error -> {
                Log.d("GroupMemberSynchronizer", "")
            }

            is RepositoryResponse.Success -> {
                localRepository.insertGroupMembersFromRemote(result.data)
                localSyncRepository.updateLastRemoteSyncTime(
                    entityType = SyncEntityType.GROUP_MEMBER,
                )
            }
        }
    }
}

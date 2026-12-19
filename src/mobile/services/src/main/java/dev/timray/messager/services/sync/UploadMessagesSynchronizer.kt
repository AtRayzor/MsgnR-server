package dev.timray.messager.services.sync

import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.timray.messager.services.remote.data.repositories.RemoteSyncRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@UploadSynchronizerKey(SyncEntityType.MESSAGE)
@ContributesIntoMap(AppScope::class, binding = binding<UploadSynchronizer>())
class UploadMessagesSynchronizer(
    localRepository: LocalOutboxRepository,
    remoteSynRepository: RemoteSyncRepository,
) : UploadSynchronizerBase(
        entityType = SyncEntityType.MESSAGE,
        localRepository = localRepository,
        remoteSynRepository = remoteSynRepository,
    )

@Inject
@UploadSynchronizerKey(SyncEntityType.CHAT)
@ContributesIntoMap(AppScope::class, binding = binding<UploadSynchronizer>())
class UploadConversationSynchronizer(
    localRepository: LocalOutboxRepository,
    remoteSynRepository: RemoteSyncRepository,
) : UploadSynchronizerBase(
        entityType = SyncEntityType.CHAT,
        localRepository = localRepository,
        remoteSynRepository = remoteSynRepository,
    )

@Inject
@UploadSynchronizerKey(SyncEntityType.CONTACT)
@ContributesIntoMap(AppScope::class, binding = binding<UploadSynchronizer>())
class UploadContactsSynchronizer(
    localRepository: LocalOutboxRepository,
    remoteSynRepository: RemoteSyncRepository,
) : UploadSynchronizerBase(
        entityType = SyncEntityType.CONTACT,
        localRepository = localRepository,
        remoteSynRepository = remoteSynRepository,
    )

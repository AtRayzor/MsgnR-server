package dev.timray.messager.services.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.timray.messager.services.data.local.repositories.LocalConversationRepository
import dev.timray.messager.services.data.remote.repositories.RemoteConversationRepository

@HiltWorker
class ConversationsSyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        val localRepository: LocalConversationRepository,
        val remoteRepository: RemoteConversationRepository,
    ) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result {
            val lastSync = localRepository.getLastSyncedAtTime()
            TODO()
        }
    }

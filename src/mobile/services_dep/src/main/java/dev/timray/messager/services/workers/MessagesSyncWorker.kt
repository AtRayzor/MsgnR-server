package dev.timray.messager.services.workers

/*@HiltWorker
class MessagesSyncWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        private val remoteMessageRepository: RemoteMessagesRepository,
        private val localMessagesRepository: LocalMessagesRepository,
    ) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result {
            val latest = localMessagesRepository.getLatestMessageTime() - OVERLAP_TIME

            return when (val result = remoteMessageRepository.(latest)) {
                is RepositoryResponse.Error<*, *> -> {
                    Result.failure()
                }

                is RepositoryResponse.Success<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    val messages = result.data as List<MessagesQueryResponse>
                    val created = messages.filter { m -> m.editedAt == null }
                    val updated = messages.filter { m -> m.editedAt != null }
                    localMessagesRepository.bulkInsert(created.toMessageEntities())
                    localMessagesRepository.bulkUpdate(updated.toUpdateMessageDTOs())

                    Result.success()
                }
            }
        }
    }*/

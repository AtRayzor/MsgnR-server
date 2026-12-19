package dev.timray.messager.utils.utils

import dev.timray.messager.utils.createJob
import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ProducerLock(
    private val parentJob: Job? = null,
) {
    companion object {
        fun create(scope: CoroutineScope): ProducerLock = ProducerLock(scope.createJob())
    }

    private val lock = Any()
    private val mutex = Mutex()

    @Volatile
    private var job: CompletableJob? = null

    fun lock() {
        if (job != null) {
            return
        }

        job = createJob()
    }

    fun release() {
        job?.complete()
        job = null
    }

    suspend fun wait() = mutex.withLock { job?.join() }

    fun createJob() = synchronized(lock) { Job(parentJob) }
}

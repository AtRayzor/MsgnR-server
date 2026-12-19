package dev.timray.messager.services.account

import android.util.Log
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.events.UserInfoEvent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

@Inject
@SingleIn(AppScope::class)
internal class DbUserInfoListener(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    private val userInfoCache: UserInfoCache,
    private val eventDispatcher: EventDispatcher,
) {
    private val syncLock = Any()
    private var job: Job? = null

    fun start() =
        synchronized(syncLock) {
            if (job != null) {
                return@synchronized
            }

            job = coroutineScope.launch { listen() }
        }

    fun stop() =
        synchronized(syncLock) {
            job?.cancel()
            job = null
        }

    private suspend fun listen() =
        supervisorScope {
        }
}

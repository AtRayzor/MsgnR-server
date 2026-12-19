package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.services.local.data.repositories.LocalOutboxRepository
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.workers.WorkScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map

// @Inject
// @ContributesIntoSet(AppScope::class, binding = binding<Task>())
class OutboxListenerTaskDep(
    private val localRepository: LocalOutboxRepository,
    private val scheduler: WorkScheduler,
    private val stateProvider: AppStateProvider,
) : BackgroundTask {
    override suspend fun run() =
        coroutineScope {
            stateProvider
                .stateFlow
                .map { state -> state.account }
                .filterIsInstance<AccountState.Authorized>()
                .let { accountFlow ->
                    combineTransform(accountFlow, localRepository.hasChangesTick()) { _, _ ->
                        Log.d("Tasks", "Emitting combined tick")
                        emit(Unit)
                    }
                }.collect {
                    try {
                    } catch (tr: Throwable) {
                        coroutineScope {
                            if (tr is CancellationException) {
                                ensureActive()
                            }
                            Log.d("Tasks", "Scheduling data sync failed.")
                        }
                    }
                }
        }
}

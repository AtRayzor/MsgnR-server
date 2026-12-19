package dev.timray.messager.services.tasks

import dev.timray.messager.services.state.AppState
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

internal interface Task

internal interface BackgroundTask : Task {
    suspend fun run()
}

internal sealed interface ConditionalTaskContext {
    val state: AppState
    val event: Any?

    fun updateState(updater: (AppState) -> AppState)
}

internal class ConditionalTaskContextImpl(
    override val state: AppState = AppState.Loading(),
    override val event: Any? = null,
    private val hoistStateUpdater: ((AppState) -> AppState) -> Unit = {},
) : ConditionalTaskContext {
    override fun updateState(updater: (AppState) -> AppState) {
        hoistStateUpdater(updater)
    }
}

internal sealed interface ConditionalTaskBase : Task {
    context(context: ConditionalTaskContext)
    fun shouldRun(): Boolean
}

internal interface ConditionalTask : ConditionalTaskBase {
    context(context: ConditionalTaskContext)
    suspend fun run()
}

internal interface ConditionalBackgroundTask : ConditionalTaskBase {
    context(context: ConditionalTaskContext)
    suspend fun run()
}

internal interface PeriodicTask : Task {
    val interval: Duration

    context(context: ConditionalTaskContext)
    suspend fun run()

    context(context: ConditionalTaskContext)
    fun shouldRun(): Boolean
}

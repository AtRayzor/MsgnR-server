package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.services.connection.ConnectionMonitor
import dev.timray.messager.services.connection.ServerMonitor
import dev.timray.messager.services.events.NetworkEvent
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.ConnectionState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenConnectionNoneTask(
    private val connectionMonitor: ConnectionMonitor,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.Loading

        Log.d("Tasks-net", "Begin monitoring network connection.")
        context.updateState { state.copy(connection = ConnectionState.CheckingConnection) }
        connectionMonitor.run()
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading &&
            context.state.connection is ConnectionState.None
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenConnectionEstablishedTask(
    private val serverMonitor: ServerMonitor,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        Log.d("Tasks-net", "Network connection confirmed.")
        serverMonitor.start()
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is NetworkEvent.ConnectionEstablished
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenConnectionNotFoundTask(
    private val serverMonitor: ServerMonitor,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.NotError

        Log.d("Tasks", "Network connection is NOT available.")
        serverMonitor.stop()

        context.updateState {
            when (state) {
                is AppState.Loading -> state.copy(connection = ConnectionState.Disconnected)
                is AppState.Running -> state.copy(connection = ConnectionState.Disconnected)
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is NetworkEvent.ConnectionNotFound
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenServerConnectionCheckPassedTask : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.NotError

        Log.d("Tasks-net", "Server connection check passed.")
        context.updateState {
            when (state) {
                is AppState.Loading -> state.copy(connection = ConnectionState.ServerAvailable)
                is AppState.Running -> state.copy(connection = ConnectionState.ServerAvailable)
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is NetworkEvent.ServerConnectionCheckPassed
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenServerConnectionCheckFailedTask : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.NotError

        Log.d("Tasks", "Server connection check failed.")
        context.updateState {
            when (state) {
                is AppState.Loading -> state.copy(connection = ConnectionState.Disconnected)
                is AppState.Running -> state.copy(connection = ConnectionState.Disconnected)
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is NetworkEvent.ServerConnectionCheckFailed
}

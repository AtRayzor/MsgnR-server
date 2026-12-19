package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.DispatchedEventSource
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateStore
import dev.timray.messager.utils.createJob
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.incrementAndFetch
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.milliseconds

@Inject
@SingleIn(AppScope::class)
internal class TaskRunner(
    taskSet: Set<Task>,
    private val source: DispatchedEventSource,
    @AppCoroutineScope private val scope: CoroutineScope,
    private val stateStore: AppStateStore,
) {
    private val contextProvider = ContextProvider()

    // private val runnerDispatcher = Executors.newFixedThreadPool(16).asCoroutineDispatcher()
    private val runnerScope by lazy { scope.newCoroutineScope() }
    private val periodicJobs = ConcurrentHashMap<KClass<*>, Job>()
    private val eventFlow: Flow<Any?>
        get() =

            source.eventFlow
                .map { event -> event as Any? }
                .onStart { emit(null as Any?) }
                .distinctUntilChanged()
                .buffer(capacity = 32)

    private val stateUpdater = ::updateAppState

    @OptIn(ExperimentalAtomicApi::class)
    private val lastRecordedContext = AtomicReference<ConditionalTaskContext?>(null)

    @OptIn(ExperimentalAtomicApi::class)
    private val contextFlow: Flow<ConditionalTaskContext>
        get() =
            combineTransform(stateStore.stateFlow, eventFlow) { state, event ->
                ConditionalTaskContextImpl(state, event, stateUpdater)
                    .also { ctx -> emit(ctx) }
            }.catch { cause ->
                coroutineScope {
                    if (cause is CancellationException) {
                        ensureActive()
                    }
                    Log.e(
                        "TaskRunner-emit",
                        "An upstream exception was caught while collecting " +
                            "'ConditionalTaskContext' values.",
                    )
                }
            }.distinctUntilChanged()
                .onEach { ctx ->
                    if (ctx == lastRecordedContext.load()) {
                        return@onEach
                    }
                    Log.d(
                        "TaskRunner-emit",
                        "Emitting context with state of type '${ctx.state::class}', " +
                            "\nAccountState of type '${ctx.state.account::class}', " +
                            "\nConnectionState of type '${ctx.state.connection::class}' " +
                            "\nand event of type '${(
                                ctx.event?.let { c ->
                                    c::class
                                }
                            )}'",
                    )
                }.buffer(capacity = Channel.BUFFERED)

    private val backgroundTasks = taskSet.filterIsInstance<BackgroundTask>()

    private val conditionalTasks = taskSet.filterIsInstance<ConditionalTask>()

    private val periodicTasks = taskSet.filterIsInstance<PeriodicTask>()

    private val conditionalBackgroundTaskRunners =
        taskSet
            .filterIsInstance<ConditionalBackgroundTask>()
            .map { task ->
                ConditionalBackgroundTaskRunner(
                    task = task,
                    scope = runnerScope,
                )
            }

    fun run() {
        Log.d("TaskRunner-run", "Starting TaskRunner.")

        runnerScope.launch {
            supervisorScope {
                launch {
                    launchBackgroundTasks()
                }

                launch {
                    contextFlow.collect { ctx -> runAllConditionalTasks(ctx) }
                }
            }
        }
    }

    private suspend fun runAllConditionalTasks(context: ConditionalTaskContext) =
        supervisorScope {
            launch {
                updateConditionalBackgroundTasks(context)
            }

            launch {
                schedulePeriodicJobs(context)
            }

            launch {
                runConditionalTasks(context)
            }
        }

    fun kill() {
        runnerScope.cancel()
    }

    private suspend fun launchConditionalBackgroundTasks() =
        contextFlow
            .onCompletion { ctx -> }
            .collect { ctx -> updateConditionalBackgroundTasks(ctx) }

    private suspend fun updateConditionalBackgroundTasks(context: ConditionalTaskContext) =
        supervisorScope {
            conditionalBackgroundTaskRunners.forEach { runner ->
                ensureActive()
                launch {
                    runner.update(context)
                }
            }
        }

    private fun updateAppState(updater: (AppState) -> AppState) {
        stateStore.updateState(updater)
    }

    private suspend fun listenForTaskContexts() {
        contextFlow
            .distinctUntilChanged()
            .collect { ctx -> runConditionalTasks(ctx) }
    }

    @OptIn(ExperimentalAtomicApi::class)
    private suspend fun runConditionalTasks(context: ConditionalTaskContext) =
        supervisorScope {
            conditionalTasks
                .filter { task -> with(context) { task.shouldRun() } }
                .forEach { task ->
                    launch {
                        val isRestarting = AtomicBoolean(false)
                        val restarts = AtomicInt(0)

                        while (restarts.load() < MAX_RESTARTS) {
                            if (isRestarting.load()) {
                                restarts.incrementAndFetch()
                            }

                            runCatching {
                                with(context) {
                                    task.run()
                                    return@launch
                                }
                            }.onFailure { cause ->
                                if (cause is CancellationException) {
                                    ensureActive()
                                }
                                isRestarting.store(true)
                                Log.e(
                                    "TaskRunner",
                                    "The task with type " +
                                        "'${task::class}' failed and will attempt to restart.",
                                    cause,
                                )
                            }
                        }

                        isRestarting.store(true)
                        Log.e(
                            "TaskRunner",
                            "The task with type " +
                                "'${task::class}' has reached the maximum number of allowed " +
                                "restarts.",
                        )
                    }
                }
        }

    @OptIn(ExperimentalAtomicApi::class)
    private fun schedulePeriodicJobs(context: ConditionalTaskContext) {
        contextProvider.context = context
        periodicTasks.forEach { task ->
            val taskKlass = task::class
            when {
                with(context) { task.shouldRun() } -> {
                    if (!periodicJobs.contains(taskKlass)) {
                        periodicJobs[taskKlass] =
                            runnerScope.launch {
                                with(
                                    contextProvider,
                                ) {
                                    val isRestarting = AtomicBoolean(false)
                                    val restartCount = AtomicInt(0)

                                    while (restartCount.load() < MAX_RESTARTS) {
                                        ensureActive()

                                        if (isRestarting.load()) {
                                            restartCount.incrementAndFetch()
                                        }

                                        runCatching {
                                            runPeriodicTask(task)
                                        }.onFailure { cause ->
                                            if (cause is CancellationException) {
                                                ensureActive()
                                            }
                                            isRestarting.store(true)
                                        }
                                    }
                                }
                            }
                    }
                }

                else -> {
                    periodicJobs.remove(taskKlass)?.cancel()
                }
            }
        }
    }

    context(provider: ContextProvider)
    private suspend fun runPeriodicTask(task: PeriodicTask) =
        supervisorScope {
            while (true) {
                ensureActive()
                with(provider.context) { task.run() }
                delay(task.interval)
            }
        }

    @OptIn(ExperimentalAtomicApi::class)
    private suspend fun launchBackgroundTasks() =
        supervisorScope {
            val waitForallJob = createJob()
            backgroundTasks.forEach { task ->
                ensureActive()

                launch {
                    val restartCount = AtomicInt(0)
                    runCatching {
                        waitForallJob.join()
                        delay(20.milliseconds)
                        task.run()
                    }.onFailure { tr ->
                        if (tr is CancellationException) {
                            ensureActive()
                        }

                        if (restartCount.load() > 5) {
                            Log.d(
                                "TaskRunner",
                                "The task of type '${task::class}' exceeded the max number of restarts.",
                            )
                        }

                        task.run()
                        restartCount.incrementAndFetch()
                    }
                }
            }
            waitForallJob.complete()
        }

    private class ContextProvider {
        @OptIn(ExperimentalAtomicApi::class)
        private val atomicContext =
            AtomicReference<ConditionalTaskContext>(
                ConditionalTaskContextImpl(
                    state = AppState.Loading(),
                    event = null,
                    hoistStateUpdater = {},
                ),
            )

        @OptIn(ExperimentalAtomicApi::class)
        var context: ConditionalTaskContext
            get() = atomicContext.load()
            set(value) {
                atomicContext.store(value)
            }
    }

    private companion object {
        const val MAX_RESTARTS = 5
    }
}

private class ConditionalBackgroundTaskRunner(
    private val scope: CoroutineScope,
    private val task: ConditionalBackgroundTask,
) {
    private val cachedContext =
        MutableStateFlow<ConditionalTaskContext>(ConditionalTaskContextImpl())

    @Volatile
    private var job: Job? = null

    fun update(cotext: ConditionalTaskContext) {
        cachedContext.update { cotext }
        scope.launch { updateExecution() }
    }

    @OptIn(ExperimentalAtomicApi::class)
    private suspend fun updateExecution() =
        coroutineScope {
            if (with(cachedContext.value) { task.shouldRun() }) {
                if (job?.isActive == true) {
                    return@coroutineScope
                }

                Log.d(
                    "TaskRunner-conditionalBackgroundTask",
                    "Starting conditional background task of type '${task::class}'.",
                )

                job =
                    launch {
                        val restartCount = AtomicInt(0)
                        while (restartCount.load() < 5) {
                            try {
                                with(cachedContext.value) {
                                    task.run()
                                }
                            } catch (tr: Throwable) {
                                if (tr is CancellationException) {
                                    ensureActive()
                                }
                            }
                            restartCount.incrementAndFetch()
                        }
                    }
            } else {
                if (job?.isActive == true) {
                    Log.d(
                        "TaskRunner-conditionalBackgroundTask",
                        "Cancelling conditional background task of type '${task::class}'.",
                    )
                }
                job?.cancel()
                job = null
            }
        }
}

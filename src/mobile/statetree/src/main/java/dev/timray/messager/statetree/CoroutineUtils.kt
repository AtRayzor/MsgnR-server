package dev.timray.messager.statetree

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.newCoroutineContext
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
fun CoroutineScope.newCoroutineScope(context: CoroutineContext? = null): CoroutineScope {
    val resolvedContext =
        context ?: coroutineContext[ContinuationInterceptor] ?: Dispatchers.Default
    val job = Job(coroutineContext[Job])
    val newContext = newCoroutineContext(job + resolvedContext)

    return CoroutineScope(newContext)
}

@OptIn(ExperimentalCoroutinesApi::class)
fun CoroutineScope.newSupervisorCoroutineScope(
    context: CoroutineContext = Dispatchers.Default,
): CoroutineScope {
    val job = SupervisorJob(coroutineContext[Job])
    val newContext = newCoroutineContext(job + context)

    return CoroutineScope(newContext)
}

fun CoroutineScope.tryCancelChildJobs(): Boolean {
    val job = coroutineContext[Job]

    return job?.cancelChildren() != null
}

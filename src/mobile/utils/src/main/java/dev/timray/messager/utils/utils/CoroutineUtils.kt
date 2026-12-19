package dev.timray.messager.utils

import kotlinx.coroutines.CompletableJob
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
private fun CoroutineScope.deriveNewCoroutineContext(
    inputContext: CoroutineContext?,
    jobFactory: (Job?) -> Job = { parentJob -> Job(parentJob) },
): CoroutineContext {
    val derivedDispatchers = coroutineContext[ContinuationInterceptor]
    val job = jobFactory(coroutineContext[Job])
    val resolvedContext = inputContext ?: derivedDispatchers ?: Dispatchers.Default

    return newCoroutineContext(job + resolvedContext)
}

fun CoroutineScope.newCoroutineScope(context: CoroutineContext? = null): CoroutineScope =
    CoroutineScope(deriveNewCoroutineContext(context))

fun CoroutineScope.newSupervisorCoroutineScope(context: CoroutineContext? = null): CoroutineScope =
    CoroutineScope(deriveNewCoroutineContext(context) { parentJob -> SupervisorJob(parentJob) })

fun CoroutineScope.tryCancelChildJobs(): Boolean {
    val job = coroutineContext[Job]

    return job?.cancelChildren() != null
}

fun CoroutineScope.createJob(): CompletableJob = Job(coroutineContext[Job])

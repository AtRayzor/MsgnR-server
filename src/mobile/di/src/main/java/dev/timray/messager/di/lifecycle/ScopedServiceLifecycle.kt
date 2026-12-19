package dev.timray.messager.di.lifecycle

import dev.timray.messager.di.AppCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

interface ScopedServiceLifecycle : AutoCloseable {
    fun initialize()
}

interface ScopedServiceLifecycleRegister {
    fun registerService(service: ScopedLifecycleService)

    fun registerCloseable(autoCloseable: AutoCloseable)
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<ScopedServiceLifecycle>())
class ScopedServiceLifecycleImpl(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    private val closeableSet: Set<AutoCloseable>,
    private val lifecycleSet: Set<ScopedLifecycleService>,
) : ScopedServiceLifecycle {
    private val totalClosableSet = closeableSet + lifecycleSet

    override fun close() {
        coroutineScope.launch {
            totalClosableSet.forEach { service ->
                ensureActive()
                launch {
                    runCatching { service.close() }
                }
            }
        }
    }

    override fun initialize() {
        coroutineScope.launch {
            lifecycleSet.forEach { service ->
                ensureActive()
                launch {
                    runCatching { service.initialize() }
                }
            }
        }
    }
}

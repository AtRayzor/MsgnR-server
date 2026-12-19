package dev.timray.messager.di.lifecycle

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.ExperimentalMetroApi
import dev.zacsweers.metro.Multibinds
import dev.zacsweers.metro.OnGraphClose
import dev.zacsweers.metro.OnGraphInit

@OptIn(ExperimentalMetroApi::class)
@ContributesTo(AppScope::class)
interface ScopedServiceLifecycleGraphContributions {
    @Multibinds(allowEmpty = true)
    val autoCloseableServices: Set<AutoCloseable>

    @Multibinds(allowEmpty = true)
    val lifecycleServices: Set<ScopedLifecycleService>

    val lifecycle: ScopedServiceLifecycle

    @OnGraphInit
    fun startUp() {
        lifecycle.initialize()
    }

    @OnGraphClose
    fun shutDown() {
        lifecycle.close()
    }
}

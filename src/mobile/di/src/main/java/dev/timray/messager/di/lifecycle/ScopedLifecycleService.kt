package dev.timray.messager.di.lifecycle

interface ScopedLifecycleService : AutoCloseable {
    fun initialize()
}

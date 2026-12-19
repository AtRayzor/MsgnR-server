package dev.timray.messager.app

import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

interface ViewModelLifecycle {
    fun addOnClearedListener(listener: OnClearedListener)

    fun removeOnClearedListener(listener: OnClearedListener)

    fun interface OnClearedListener {
        fun onCleared()
    }
}

@Inject
@SingleIn(ViewModelScope::class)
@ContributesBinding(ViewModelScope::class, binding = binding<ViewModelLifecycle>())
class ViewModelLifecycleImpl :
    ViewModelLifecycle,
    AutoCloseable {
    private val listeners = LinkedHashSet<ViewModelLifecycle.OnClearedListener>()
    private var cleared = false

    override fun addOnClearedListener(listener: ViewModelLifecycle.OnClearedListener) {
        check(!cleared) { "ViewModel was already cleared" }
        listeners += listener
    }

    override fun removeOnClearedListener(listener: ViewModelLifecycle.OnClearedListener) {
        listeners -= listener
    }

    // Called by the ViewModel via addCloseable
    override fun close() {
        cleared = true
        listeners.toList().forEach { it.onCleared() }
        listeners.clear()
    }
}

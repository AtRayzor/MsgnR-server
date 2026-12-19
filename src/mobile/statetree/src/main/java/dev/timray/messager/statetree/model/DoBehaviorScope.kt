package dev.timray.messager.statetree.model

import dev.timray.messager.statetree.StateTreeDsl
import dev.timray.messager.statetree.newCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@StateTreeDsl
class DoBehaviorScope<S : Any> internal constructor(
    private val treeContext: InternalGenericTreeContext<S>,
) : CoroutineScope by treeContext.coroutineScope.newCoroutineScope() {
    val state: S = treeContext.state
    val event: Event? = treeContext.event

    val eventFlow = treeContext.eventFlow

    fun <T : Any> getService(klass: KClass<T>): T? = treeContext.services[klass as KClass<Any>] as? T

    fun updateState(newState: S) {
        treeContext.updateState { newState }
    }

    fun updateState(updater: (S) -> S) {
        treeContext.updateState(updater)
    }

    inline fun <reified T : Any> getService() = getService(T::class)

    inline fun <reified T : Any> getRequiredService(): T =
        getService<T>() ?: error("No service of type of type ${T::class.qualifiedName} was registered.")
}

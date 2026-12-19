package dev.timray.messager.statetree.builder

import kotlinx.coroutines.CoroutineScope

sealed interface StateTreeBuilderScope<S : Any> : StateTreeRootBuilderScope<S> {
    var executionScope: CoroutineScope?
    var initialState: S?

    fun registerService(
        key: Any,
        instance: Any,
    )

    fun registerServices(serviceMap: Map<Any, Any>)
}

internal class StateTreeBuilderScopeImpl<S : Any>(
    val name: Any?,
    val rootBuilder: StateTreeRootBuilderScopeImpl<S> = StateTreeRootBuilderScopeImpl(name),
    override var executionScope: CoroutineScope?,
    override var initialState: S?,
) : StateTreeBuilderScope<S>,
    StateTreeRootBuilderScope<S> by rootBuilder {
    val services = mutableMapOf<Any, Any>()

    override fun registerService(
        key: Any,
        instance: Any,
    ) {
        TODO("Not yet implemented")
    }

    override fun registerServices(serviceMap: Map<Any, Any>) {
        TODO("Not yet implemented")
    }
}

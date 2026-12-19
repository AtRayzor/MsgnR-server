package dev.timray.messager.statetree.model

import dev.timray.messager.statetree.StateTreeDsl

@StateTreeDsl
class EntryBehaviorScope<S : Any> internal constructor(
    private val treeContext: InternalGenericTreeContext<S>,
) {
    val state: S = treeContext.state

    fun updateState(newState: S) {
        treeContext.updateState { newState }
    }

    fun updateState(updater: (S) -> S) {
        treeContext.updateState(updater)
    }
}

@StateTreeDsl
class ExitBehaviorScope<S : Any> internal constructor(
    private val treeContext: InternalGenericTreeContext<S>,
    val status: BinaryStatus,
) {
    val state: S = treeContext.state

    fun updateState(newState: S) {
        treeContext.updateState { newState }
    }

    fun updateState(updater: (S) -> S) {
        treeContext.updateState(updater)
    }
}

package dev.timray.messager.lib.hdsm.dsl

import dev.timray.messager.lib.hdsm.StateDescriptor
import dev.timray.messager.lib.hdsm.state.State

internal sealed class StateMachineBuilderContext {
    abstract val descriptors: List<StateDescriptor<*, *>>

    data class Initial(
        override val descriptors: MutableList<StateDescriptor<*, *>> = mutableListOf(),
    ) : StateMachineBuilderContext()

    data class Current(
        val currentId: Any,
        val parentId: Any? = null,
        override val descriptors: List<StateDescriptor<*, *>> = emptyList(),
    ) : StateMachineBuilderContext() {

        fun updateParentId(parentId: Any): Current = copy(parentId = parentId)

        fun addDescriptor(descriptor: StateDescriptor<*, *>): Current=
            copy(descriptors = descriptors + descriptor)
    }

    fun updateId(id: Any): Current =
        when(this) {
            is Current -> copy(currentId = id)
            is Initial -> Current(currentId = id)
        }
}
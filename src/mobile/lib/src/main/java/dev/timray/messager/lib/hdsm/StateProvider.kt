package dev.timray.messager.lib.hdsm

import dev.timray.messager.lib.hdsm.state.GenericState
import dev.timray.messager.lib.hdsm.state.State
import dev.timray.messager.lib.hdsm.state.Transition
import jdk.jfr.Event
import javax.naming.Context


class StateDescriptor<Event, S: State> internal constructor(
    val id: Any,
    val parentId: Any? = null,
    val transitions: List<Transition<Event>> = emptyList(),
    val entryAction: (suspend (S) -> Unit)? = null,
    val exitAction: (suspend (S) -> Unit)? = null,
    val work: (suspend (S) -> Unit)? = null,
    val children: List<StateDescriptor<Event, *>> = emptyList(),
    val stateObject: State? = null
)

internal data class StateProvider<Context, S : State, Event>(
    val id: Any,
    val parentId: Any,
    val transitions: List<Transition<Event>> = emptyList(),
    val entryAction: (suspend (S) -> Unit)? = null,
    val exitAction: (suspend (S) -> Unit)? = null,
    val factory: (Context) -> S,
)

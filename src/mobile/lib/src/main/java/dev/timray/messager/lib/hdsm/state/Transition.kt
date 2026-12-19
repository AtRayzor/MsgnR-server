package dev.timray.messager.lib.hdsm.state

interface Transition<in Event> {
    val sourceId: Any
    val targetId: Any
    val action: (State, Event) -> State
}

data class TransitionImpl<in Event>(
    override val sourceId: Any,
    override val targetId: Any,
    override val action: (State, Event) -> State,
) : Transition<Event>
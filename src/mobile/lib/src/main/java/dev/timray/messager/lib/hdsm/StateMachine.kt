package dev.timray.messager.lib.hdsm

import dev.timray.messager.lib.hdsm.dsl.StateMachineBuilderScope
import dev.timray.messager.lib.hdsm.state.GenericState
import kotlinx.coroutines.CoroutineScope

abstract class StateMachine<Event> : GenericState<StateMachine<Event>> {
    companion object {
        fun <Event> create(
            scope: CoroutineScope,
            build: StateMachineBuilderScope<Event>.() -> Unit,
        ) {
        }
    }
}

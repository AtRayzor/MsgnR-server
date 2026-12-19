package dev.timray.messager.lib.hdsm.dsl

import dev.timray.messager.lib.hdsm.StateDescriptor
import dev.timray.messager.lib.hdsm.state.GenericState
import dev.timray.messager.lib.hdsm.state.State
import dev.timray.messager.lib.hdsm.state.StateWithContext
import dev.timray.messager.lib.hdsm.state.SuperState
import dev.timray.messager.lib.hdsm.state.Transition
import dev.timray.messager.lib.hdsm.state.TransitionImpl
import dev.timray.messager.lib.hdsm.utils.generateRandomId

@DslMarker
annotation class StateMachineDsl

@StateMachineDsl
interface StateMachineDslScope

interface StateMachineBuilderScope<Event> : StateMachineDslScope {
    fun <E : Event, S : State> state(state: S): StateDescriptor<E, S>

    fun <E : Event> state(
        id: Any? = null,
        build: StateBuilderScope<E, State>.() -> Unit,
    ): StateDescriptor<E, State>

    fun <E : Event, Context> stateWithContext(
        id: Any? = null,
        build: StateBuilderScope<E, StateWithContext<Context>>.() -> Unit,
    ): StateDescriptor<E, State>

    fun <E : Event> superState(
        id: Any? = null,
        build: SuperStateBuilderScope<E, State>.() -> Unit,
    ): StateDescriptor<E, State>
}


interface StateBuilderScope<Event, S : State> : StateMachineDslScope {
    fun <Target : State> addTransition(targetId: Any, action: (S, Event) -> Target)
    fun onEntry(action: suspend (S) -> Unit)
    fun onExit(action: suspend (S) -> Unit)

    fun work(action: suspend (S) -> Unit)
}

interface SuperStateBuilderScope<Event, S : State> : StateBuilderScope<Event, S> {
    fun <E : Event, S : State> addState(id: Any? = null, childState: State): StateDescriptor<E, S>

    fun <E : Event> addState(
        id: Any? = null,
        build: StateBuilderScope<E, State>.() -> Unit,
    ): StateDescriptor<E, State>

    fun <E : Event, Context> addStateWithContext(
        id: Any? = null,
        build: StateBuilderScope<E, StateWithContext<Context>>.() -> Unit,
    ): StateDescriptor<E, StateWithContext<Context>>

    fun <E : Event> addSuperState(
        id: Any? = null,
        build: StateBuilderScope<E, SuperState>.() -> Unit,
    ): StateDescriptor<E, State>
}


internal class StateMachineBuilderScopeImpl<Event> :
    StateMachineBuilderScope<Event> {
    var context: StateMachineBuilderContext = StateMachineBuilderContext.Initial()


    override fun <E : Event, S : State> state(state: S): StateDescriptor<E, S> {
        val stateDescriptor = StateDescriptor<E, S>(id = state.id)
        context = context.updateId(state.id).addDescriptor(stateDescriptor)

        return stateDescriptor
    }

    override fun <E : Event> state(
        id: Any?,
        build: StateBuilderScope<E, State>.() -> Unit
    ): StateDescriptor<E, State> {
        val resolvedId = resolveId(id)
        val updatedContext = context.updateId(resolvedId)
        val scope = StateBuilderScopeImpl<E, State>(updatedContext)

        val descriptor = StateDescriptor<E, State>(
            id = resolvedId,
            transitions = scope.transitions,
            entryAction = { scope.onEntryAction?.invoke(it) },
            exitAction = { scope.onEntryAction?.invoke(it) },
            work = { scope.workAction?.invoke(it) },
        )

        context = updatedContext.addDescriptor(descriptor)

        return descriptor
    }

    override fun <E : Event, Context> stateWithContext(
        id: Any?,
        build: StateBuilderScope<E, StateWithContext<Context>>.() -> Unit
    ): StateDescriptor<E, State> =
        state(
            id,
            build = { with(this as StateBuilderScope<E, StateWithContext<Context>>) { build() } },
        )


    override fun <E : Event> superState(
        id: Any?,
        build: SuperStateBuilderScope<E, State>.() -> Unit
    ): StateDescriptor<E, State> {
        val resolvedId = resolveId(id)
        val updatedContext = context.updateId(resolvedId)
        val scope = SuperStateBuilderScopeImpl<E>(updatedContext)

        val descriptor = StateDescriptor<E, State>(
            id = resolvedId,
            transitions = scope.transitions as List<Transition<Event>>,
            entryAction = { scope.onEntryAction?.invoke(it as SuperState) },
            exitAction = { scope.onEntryAction?.invoke(it as SuperState) },
            work = { scope.workAction?.invoke(it as SuperState) },
            children = scope.childDescriptors,
        )

        context = updatedContext.addDescriptor(descriptor)

        return descriptor
    }
}

internal abstract class StateBuilderScopeBase<Event, S : State>(
    protected val context: StateMachineBuilderContext.Current
) : StateBuilderScope<Event, S> {
    private val _transitions = mutableListOf<Transition<Event>>()
    val transitions: List<Transition<Event>>
        get() = _transitions

    var onEntryAction: (suspend (S) -> Unit)? = null
    var onExitAction: (suspend (S) -> Unit)? = null
    var workAction: (suspend (S) -> Unit)? = null

    override fun <Target : State> addTransition(targetId: Any, action: (S, Event) -> Target) {
        val newTransition = TransitionImpl<Event>(
            sourceId = context.currentId,
            targetId = targetId,
            action = { s, e -> action(s as S, e) }
        )

        _transitions.add(newTransition)
    }

    override fun onEntry(action: suspend (S) -> Unit) {
        onEntryAction = action
    }

    override fun onExit(action: suspend (S) -> Unit) {
        onExitAction = action
    }


    override fun work(action: suspend (S) -> Unit) {
        workAction = action
    }

}

internal class StateBuilderScopeImpl<Event, S : State>(context: StateMachineBuilderContext.Current) :
    StateBuilderScopeBase<Event, S>(context)


internal class SuperStateBuilderScopeImpl<Event>(
    context: StateMachineBuilderContext.Current
) : StateBuilderScopeBase<Event, State>(context), SuperStateBuilderScope<Event, State> {
    val childDescriptors = mutableListOf<StateDescriptor<Event, State>>()

    override fun <E : Event, S : State> addState(
        id: Any?,
        childState: State
    ): StateDescriptor<E, S> {
        val resolvedId = resolveId(id)
        val descriptor = StateDescriptor<E, S>(
            id = resolvedId,
            parentId = context.parentId,
            stateObject = childState
        )

        childDescriptors.add(descriptor as StateDescriptor<Event, State>)

        return descriptor
    }

    override fun <E : Event> addState(
        id: Any?,
        build: StateBuilderScope<E, State>.() -> Unit
    ): StateDescriptor<E, State> {
        val resolvedId = resolveId(id)
        val scope = StateBuilderScopeImpl<E, State>(context.updateParentId(resolvedId))
        val descriptor = StateDescriptor(
            id = resolvedId,
            parentId = context.parentId,
            transitions = scope.transitions,
            entryAction = scope.onEntryAction,
            exitAction = scope.onExitAction,
            work = scope.workAction,
        )

        childDescriptors.add(descriptor as StateDescriptor<Event, State>)

        return descriptor
    }

    override fun <E : Event, Context> addStateWithContext(
        id: Any?,
        build: StateBuilderScope<E, StateWithContext<Context>>.() -> Unit
    ): StateDescriptor<E, StateWithContext<Context>> =
        addState<E>(
            id,
            build = {
                with(this as StateBuilderScope<E, StateWithContext<Context>>) {
                    build.invoke(this)
                }
            }) as StateDescriptor<E, StateWithContext<Context>>

    override fun <E : Event> addSuperState(
        id: Any?,
        build: StateBuilderScope<E, SuperState>.() -> Unit
    ): StateDescriptor<E, State> {

        val resolvedId = resolveId(id)
        val scope = SuperStateBuilderScopeImpl<E>(context.updateParentId(resolvedId))
        val descriptor = StateDescriptor(
            id = resolvedId,
            parentId = context.parentId,
            transitions = scope.transitions,
            entryAction = scope.onEntryAction,
            exitAction = scope.onExitAction,
            work = scope.workAction,
            children = scope.childDescriptors,
        )

        childDescriptors.add(descriptor as StateDescriptor<Event, State>)

        return descriptor
    }
}

private fun resolveId(id: Any?) = id ?: generateRandomId()
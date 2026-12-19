package dev.timray.messager.lib.hdsm.state

interface State {
    val id: Any
    val parent: State?
}


interface WithEntry<in S : State> {
    val onEntry: (suspend (S) -> Unit)?
}


interface WithExit<in S : State> {
    val onExit: (suspend (S) -> Unit)?
}

interface WithWork<in S : State> {
    val work: (suspend (S) -> Unit)?
}


interface WithContext<Context> {
    val context: Context
}

interface GenericState<S : GenericState<S>> : State, WithEntry<S>, WithExit<S>,
    WithWork<S>

interface SuperState : State {
    val children: List<State>
}


interface StateWithContext<Context> : State, WithContext<Context>


interface GenericStateWithContext<S: GenericStateWithContext<S, Context>, Context>
    : GenericState<S>, StateWithContext<Context>

 interface GenericSuperState<S: GenericSuperState<S>> : SuperState, GenericState<S>

class Root internal constructor(
    override val id: Any,
) : State {
    override val parent: State? = null
}

internal data class GenericStateImpl(
    override val id: Any,
    override val parent: State?,
    override val onEntry: (suspend (GenericStateImpl) -> Unit)?,
    override val onExit: (suspend (GenericStateImpl) -> Unit)?,
    override val work: (suspend (GenericStateImpl) -> Unit)?,
) : GenericState<GenericStateImpl>

internal data class GenericSuperStateImpl(
    override val id: Any,
    override val parent: State?,
    override val children: List<State>,
    override val onEntry: (suspend (GenericSuperStateImpl) -> Unit)?,
    override val onExit: (suspend (GenericSuperStateImpl) -> Unit)?,
    override val work: (suspend (GenericSuperStateImpl) -> Unit)?,
) : GenericSuperState<GenericSuperStateImpl>

internal data class GenericStateWithContextImpl<Context>(
    override val id: Any,
    override val parent: State?,
    override val onEntry: (suspend (GenericStateWithContextImpl<Context>) -> Unit)?,
    override val onExit: (suspend (GenericStateWithContextImpl<Context>) -> Unit)?,
    override val work: (suspend (GenericStateWithContextImpl<Context>) -> Unit)?,
    override val context: Context
) : GenericStateWithContext<GenericStateWithContextImpl<Context>, Context>
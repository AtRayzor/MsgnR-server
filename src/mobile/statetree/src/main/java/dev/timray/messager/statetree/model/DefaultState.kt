package dev.timray.messager.statetree.model

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import org.jetbrains.annotations.VisibleForTesting

internal class DefaultLeafState<S : Any>(
    name: Any?,
    defaultExitStatus: BinaryStatus = BinaryStatus.SUCCESS,
    private val entryBehavior: (EntryBehaviorScope<S>.() -> Unit)? = null,
    private val exitBehavior: (ExitBehaviorScope<S>.() -> CompletionStatus)? = null,
    private val doBehavior: (suspend (DoBehaviorScope<S>).() -> CompletionStatus)? = null,
    private val onTickBehavior: TreeContext<S>.() -> Status,
) : LeafState(name = name, defaultExitStatus = defaultExitStatus) {
    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun onEnter() {
        with(EntryBehaviorScope(context.asInternal() as InternalGenericTreeContext<S>)) {
            entryBehavior ?: return@with
            entryBehavior()
        }
    }

    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun onExit() =
        status
            ?.toBinaryStatusOrNull()
            ?.let { status ->
                with(
                    ExitBehaviorScope(
                        treeContext = context.asInternal() as InternalGenericTreeContext<S>,
                        status = status,
                    ),
                ) {
                    exitBehavior ?: return@with CompletionStatus.DEFAULT
                    exitBehavior()
                }
            } ?: CompletionStatus.DEFAULT

    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun onTick(): Status = with(context as TreeContext<S>) { onTickBehavior() }

    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun doActivity(): Deferred<CompletionStatus> =
        context
            .asInternal()
            .coroutineScope
            .async {
                with(DoBehaviorScope(context.asInternal() as InternalGenericTreeContext<S>)) {
                    doBehavior ?: return@async CompletionStatus.DEFAULT
                    doBehavior()
                }
            }

    internal val hasEntryBehavior
        @VisibleForTesting
        get() = entryBehavior != null

    internal val hasExitBehavior
        @VisibleForTesting
        get() = exitBehavior != null

    internal val hasDoBehavior
        @VisibleForTesting
        get() = doBehavior != null
}

@Suppress("UNCHECKED_CAST")
class DefaultCompositeState<S : Any>(
    name: Any?,
    child: Node,
    defaultExitStatus: BinaryStatus = BinaryStatus.SUCCESS,
    private val entryBehavior: (EntryBehaviorScope<S>.() -> Unit)? = null,
    private val exitBehavior: (ExitBehaviorScope<S>.() -> CompletionStatus)? = null,
    private val doBehavior: (suspend (DoBehaviorScope<S>).() -> CompletionStatus)? = null,
    private val onTickBehavior: CompositeStateTickContext<S>.() -> Status,
) : CompositeState(name = name, child = child, defaultExitStatus = defaultExitStatus) {
    context(context: CompositeStateTickContext<Any>)
    override suspend fun onTick(): Status =
        with(context as CompositeStateTickContext<S>) {
            onTickBehavior()
        }

    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun onEnter() {
        with(EntryBehaviorScope(context.asInternal() as InternalGenericTreeContext<S>)) {
            entryBehavior ?: return@with
            entryBehavior()
        }
    }

    @Suppress("UNCHECKED_CAST")
    context(context: TreeContextBase)
    override fun onExit() =
        status
            ?.toBinaryStatusOrNull()
            ?.let { status ->
                with(
                    ExitBehaviorScope(
                        treeContext = context.asInternal() as InternalGenericTreeContext<S>,
                        status = status,
                    ),
                ) {
                    exitBehavior ?: return@with CompletionStatus.DEFAULT
                    exitBehavior()
                }
            } ?: CompletionStatus.DEFAULT

    context(context: TreeContextBase)
    override fun doActivity(): Deferred<CompletionStatus> =
        context
            .asInternal()
            .coroutineScope
            .async {
                with(DoBehaviorScope(context.asInternal() as InternalGenericTreeContext<S>)) {
                    doBehavior ?: return@async CompletionStatus.DEFAULT
                    doBehavior()
                }
            }

    internal val hasEntryBehavior
        @VisibleForTesting
        get() = entryBehavior != null

    internal val hasExitBehavior
        @VisibleForTesting
        get() = exitBehavior != null
}

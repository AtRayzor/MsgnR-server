package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.StateTreeDsl

@StateTreeDsl
sealed interface UpdaterOrCompositeStateBuilderScope<S : Any> :
    CoreStateBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

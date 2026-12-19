package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Node

internal data class SetChildContainer<N : Node>(
    var setChild: (BuilderScopeBase<N, BuilderScope>) -> Unit = {},
)

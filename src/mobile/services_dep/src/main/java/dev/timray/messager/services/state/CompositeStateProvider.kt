package dev.timray.messager.services.state

import dev.timray.messager.statetree.builder.CompositeStateBuilderScope

interface CompositeStateProvider<S : Any> {
    fun CompositeStateBuilderScope<S>.builder()
}

context(scope: CompositeStateBuilderScope<S>)
fun <S : Any> CompositeStateProvider<S>.build() =
    with(scope) {
        with(this@build) {
            builder()
        }
    }

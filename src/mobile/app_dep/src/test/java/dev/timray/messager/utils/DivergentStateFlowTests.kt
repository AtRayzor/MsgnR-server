package dev.timray.messager.utils

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch

class DivergentStateFlowTests :
    ShouldSpec({
        coroutineTestScope = true

        context("DivergentStateFlow") {
            should("diverge from upstream after update called.") {
                var collected = mutableListOf<Int>()
                val scope = newCoroutineScope(testCoroutineScheduler)
                val channel = Channel<Int>(capacity = Channel.UNLIMITED)
                val flow = channel.consumeAsFlow()
                val divergentFlow = flow.divergentStateIn(scope, 0)

                launch {
                    divergentFlow.collect { n ->
                        collected.add(n)
                    }
                }

                scope.cancel()
            }
        }
    })

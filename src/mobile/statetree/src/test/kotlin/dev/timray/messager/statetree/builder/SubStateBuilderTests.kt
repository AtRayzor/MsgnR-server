package dev.timray.messager.statetree.builder

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.nulls.shouldNotBeNull

class SubStateBuilderTests :
    ShouldSpec({
        context("SubStateFilterBuilderScope") {
            should("successfully build SubStateFilter decorator node") {
                val subStateBuilder =
                    SubStateBuilderScopeImpl(
                        name = null,
                        klass = TestState::class,
                        predicate = { true },
                    ).apply { addLeafState() }
                        .build()

                subStateBuilder.shouldNotBeNull()
            }

            should("successfully build SubStateFilter node from receiver") {
                val subStateBuilder =
                    SubStateBuilderScopeImpl(
                        name = null,
                        klass = TestModel::class,
                        predicate = { true },
                    ).apply {
                        testBuilder {
                            addLeafState()
                        }
                    }.build()

                subStateBuilder.shouldNotBeNull()
            }
        }
    }) {
    private object TestState

    sealed interface TestDerivable

    object TestDerivableChild : TestDerivable

    sealed interface TestModel {
        data class TestChild(
            val testDerivable: TestDerivable,
        ) : TestModel
    }

    private companion object {
        fun DecoratorChildBuilderScope<TestModel>.testBuilder(block: DecoratorBuilderScope<TestDerivableChild>.() -> Unit) {
            addSubStateFilter<TestModel, TestModel.TestChild> {
                addDeriver(
                    derive = { model -> model.testDerivable },
                    update = { s, d -> s },
                ) {
                    addSubStateFilter<TestDerivable, TestDerivableChild>("RunningAuthorizingInnerFilter") {
                        block()
                    }
                }
            }
        }
    }
}

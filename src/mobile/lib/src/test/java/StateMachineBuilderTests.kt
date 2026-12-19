import dev.timray.messager.lib.hdsm.StateDescriptor
import dev.timray.messager.lib.hdsm.dsl.StateMachineBuilderScope
import dev.timray.messager.lib.hdsm.dsl.StateMachineBuilderScopeImpl
import dev.timray.messager.lib.hdsm.state.GenericState
import dev.timray.messager.lib.hdsm.state.State
import jdk.jfr.Event
import org.junit.Test
import org.junit.jupiter.api.assertNotNull

class StateMachineBuilderTests {
    @Test
    fun `Correctly builds single state descriptor`() {
        var descriptor: StateDescriptor<TestEvent, State>? = null

        mockCreate {
            descriptor = state(id = "first") {
                onEntry { }
                onExit { }
            }
        }

        assertNotNull(descriptor)
        assert(descriptor.id == "first")
        assert(descriptor.parentId == null)
        assertNotNull(descriptor.entryAction)
        assertNotNull(descriptor.exitAction)
    }

    @Test
    fun `Correctly builds super-state with children group`() {
        var parentDescriptor: StateDescriptor<TestEvent.Event1, State>? = null

        mockCreate {
            parentDescriptor = superState<TestEvent.Event1>(id = "parent") {
                addState(id = "child1") {
                }


                addState<NestedContext.Child2Context>(id = "child2") {
                }


                addState<NestedContext.Child3Context>(id = "child3") {
                }

                addState(id = "child4")
            }
        }

        assertNotNull(parentDescriptor)
        assert(parentDescriptor.id == "parent")
        assert(parentDescriptor.children.size == 4)
        assert(parentDescriptor.children[0].id == "child1")
        assert(parentDescriptor.children[0].parentId == "parent")
        assert(parentDescriptor.children[1].id == "child2")
        assert(parentDescriptor.children[1].parentId == "parent")
        assert(parentDescriptor.children[2].id == "child3")
        assert(parentDescriptor.children[2].parentId == "parent")
        assert(parentDescriptor.children[3].id == "child4")
        assert(parentDescriptor.children[3].parentId == "parent")
    }

    @Test
    fun `Correctly builds nested super states`() {
        var parentDescriptor: StateDescriptor<TestEvent>? = null

        mockCreate {
            parentDescriptor = superState(id = "parent") {
                addSuperState<NestedContext.SuperChild>(id = "child1") {
                    addSuperState<NestedContext.SuperChild.Grandchild>(id = "grandchild") {
                        addState<NestedContext.SuperChild.Grandchild.GreatGrandChild>(id = "great-grandchild") {
                        }
                    }
                }

                addState<NestedContext.Child2Context>(id = "child2") {
                }
            }
        }


        assertNotNull(parentDescriptor)
        assert(parentDescriptor.id == "parent")
        assert(parentDescriptor.children.size == 2)
        assert(parentDescriptor.children[0].id == "child1")
        assert(parentDescriptor.children[0].parentId == "parent")
        assert(parentDescriptor.children[1].id == "child2")
        assert(parentDescriptor.children[1].parentId == "parent")
        assert(parentDescriptor.children[0].children.size == 1)
        assert(parentDescriptor.children[0].children[0].id == "grandchild")
        assert(parentDescriptor.children[0].children[0].parentId == "child1")
        assert(parentDescriptor.children[0].children[0].children.size == 1)
        assert(parentDescriptor.children[0].children[0].children[0].id == "great-grandchild")
        assert(parentDescriptor.children[0].children[0].children[0].parentId == "grandchild")
    }

    @Test
    fun `Correctly builds transitions`() {
        var parentDescriptor: StateDescriptor<TestEvent>? = null

        mockCreate {
            parentDescriptor = superState(id = Parent) {

                addTransition<NestedContext.SuperChild>(Child1) { _, _ ->
                    NestedContext.SuperChild
                }

                addTransition(Child2) { _, _ ->
                    NestedContext.Child2Context
                }

                addSuperState<NestedContext.SuperChild>(id = Child1) {


                    addSuperState<NestedContext.SuperChild.Grandchild>(id = GrandChild1) {
                        addTransition(Child2) { _, _ ->
                            NestedContext.Child2Context
                        }

                        addState<NestedContext.SuperChild.Grandchild.GreatGrandChild>(id = "great-grandchild") {

                        }
                    }

                    addState(GrandChild2)
                }

                addState<NestedContext.Child2Context>(id = Child2) {

                }
            }
        }


        assertNotNull(parentDescriptor)
        assert(parentDescriptor.id == "parent")
        assert(parentDescriptor.children.size == 2)
        assert(parentDescriptor.children[0].id == "child1")
        assert(parentDescriptor.children[0].parentId == "parent")
        assert(parentDescriptor.children[1].id == "child2")
        assert(parentDescriptor.children[1].parentId == "parent")
        assert(parentDescriptor.children[0].children.size == 1)
        assert(parentDescriptor.children[0].children[0].id == "grandchild")
        assert(parentDescriptor.children[0].children[0].parentId == "child1")
        assert(parentDescriptor.children[0].children[0].children.size == 1)
        assert(parentDescriptor.children[0].children[0].children[0].id == "great-grandchild")
        assert(parentDescriptor.children[0].children[0].children[0].parentId == "grandchild")
    }
}


object Parent
object Child1
object Child2
object GrandChild1
object GrandChild2


private sealed class TestEvent(val name: String) {
    object Event1 : TestEvent("event1")
    object Event2 : TestEvent("event2")
    object Event3 : TestEvent("event3")
    object Event4 : TestEvent("event4")
}


object SimpleContext

sealed interface NestedContext {
    object Child1Context : NestedContext
    object Child2Context : NestedContext
    object Child3Context : NestedContext

    sealed class SuperChild : NestedContext {
        sealed class Grandchild : SuperChild() {
            object GreatGrandChild : Grandchild()
        }

        companion object : SuperChild()
    }
}


private fun mockCreate(build: StateMachineBuilderScope<TestEvent>.() -> Unit) {
    val scope = StateMachineBuilderScopeImpl<TestEvent>().apply { build() }
}
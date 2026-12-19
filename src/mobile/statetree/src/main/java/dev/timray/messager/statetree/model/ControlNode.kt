package dev.timray.messager.statetree.model

sealed interface ControlNode : DecoratorOrControlNode

sealed class ControlNodeBase(
    name: Any?,
    val children: List<Node>,
) : NodeBase(name = name),
    ControlNode

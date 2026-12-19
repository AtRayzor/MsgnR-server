package dev.timray.messager.statetree.model

import dev.timray.messager.statetree.generateRandomId

internal data class NodeId(
    val value: String,
)

internal fun generateNodeId() = NodeId(generateRandomId())

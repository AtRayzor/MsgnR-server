package dev.timray.messager.services.remote.network

private const val SUBSCRIPTION_ID = "NETWORK_STATE_TREE"

enum class ConnectionFailureReason {
    NOT_FOUND,
    LOST,
}

sealed interface ConnectionMonitorState {
    object StartMonitoring : ConnectionMonitorState

    sealed interface ConnectionCheckCompleted : ConnectionMonitorState

    data class NoConnection(
        val reason: ConnectionFailureReason,
    ) : ConnectionCheckCompleted

    sealed interface ConnectionFound : ConnectionCheckCompleted {
        companion object : ConnectionFound
    }

    sealed interface ApiCheckCompleted : ConnectionFound

    object ApiCheckSucceeded : ApiCheckCompleted

    object ApiCheckFailed : ApiCheckCompleted
}

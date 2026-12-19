package dev.timray.messager.statetree.model

enum class CompletionStatus {
    SUCCESS,
    FAILURE,
    DEFAULT,
}

context(state: State)
internal fun CompletionStatus.toStatus(): Status =
    when (this) {
        CompletionStatus.SUCCESS -> {
            Status.SUCCESS
        }

        CompletionStatus.FAILURE -> {
            Status.FAILURE
        }

        CompletionStatus.DEFAULT -> {
            (state.cachedStatus ?: state.status)?.let { targetStatus ->
                if (targetStatus != Status.RUNNING) {
                    targetStatus
                } else {
                    state.defaultCompletionStatus.toStatus()
                }
            } ?: Status.SUCCESS
        }
    }

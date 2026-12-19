package dev.timray.messager.statetree.model

enum class RepeatStarted {
    ALWAYS,
    ON_FAILURE,
    ON_SUCCESS,
    ON_RUNNING,
    ON_NOT_RUNNING,
    ON_NOT_FAILURE,
    ON_NOT_SUCCESS,
}

sealed interface ContinueRepeating {
    object Infinitely : ContinueRepeating

    data class UntilCount(
        val n: Int = 2,
    ) : ContinueRepeating

    data class UntilStatus(
        val status: Status = Status.SUCCESS,
    ) : ContinueRepeating

    data class UntilNotStatus(
        val status: Status = Status.SUCCESS,
    ) : ContinueRepeating

    data class UntilStatusOrCount(
        val status: Status = Status.SUCCESS,
        val n: Int = 2,
    ) : ContinueRepeating
}

class Repeater(
    name: Any?,
    started: RepeatStarted = RepeatStarted.ALWAYS,
    continueRepeating: ContinueRepeating = ContinueRepeating.UntilCount(),
    override val child: Node,
) : DecoratorNodeBase(name) {
    private val repeatStartedPredicate: (Status) -> Boolean = buildRepeatStartedLambda(started)
    private val repeatUntilPredicate: (Int, Status) -> Boolean = buildContinueRepeatingPredicate(continueRepeating)
    private var repeatingStarted = false
    private var count: Int = 0

    context(context: TreeContextBase)
    override suspend fun handleTick(): Status {
        var childStatus: Status

        do {
            childStatus = (child as NodeBase).tick()
            val hasStarted =
                repeatingStarted.let { started ->
                    if (!started) {
                        repeatStartedPredicate(childStatus).also { returned -> repeatingStarted = returned }
                    } else {
                        started
                    }
                }

            if (!hasStarted) {
                return childStatus
            }
        } while (!repeatUntilPredicate(++count, childStatus))

        repeatingStarted = false
        count = 0

        return childStatus
    }

    private companion object {
        private fun buildRepeatStartedLambda(started: RepeatStarted): (Status) -> Boolean =
            { status ->
                when (started) {
                    RepeatStarted.ALWAYS -> true
                    RepeatStarted.ON_FAILURE -> status == Status.FAILURE
                    RepeatStarted.ON_SUCCESS -> status == Status.SUCCESS
                    RepeatStarted.ON_RUNNING -> status == Status.RUNNING
                    RepeatStarted.ON_NOT_RUNNING -> status != Status.RUNNING
                    RepeatStarted.ON_NOT_FAILURE -> status != Status.FAILURE
                    RepeatStarted.ON_NOT_SUCCESS -> status != Status.SUCCESS
                }
            }

        private fun buildContinueRepeatingPredicate(continueRepeating: ContinueRepeating): (Int, Status) -> Boolean =
            { count, status ->
                when (continueRepeating) {
                    ContinueRepeating.Infinitely -> {
                        false
                    }

                    is ContinueRepeating.UntilCount -> {
                        count > continueRepeating.n
                    }

                    is ContinueRepeating.UntilStatus -> {
                        count != 1 && status == continueRepeating.status
                    }

                    is ContinueRepeating.UntilNotStatus -> {
                        count != 1 && status == continueRepeating.status
                    }

                    is ContinueRepeating.UntilStatusOrCount -> {
                        count > continueRepeating.n ||
                            status == continueRepeating.status
                    }
                }
            }
    }
}

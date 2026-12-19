package dev.timray.messager.statetree.model

interface Event

object NullEvent : Event

internal sealed interface InternalEvent : Event

internal object StateChangedEvent : InternalEvent

internal data class CompletionEvent(
    val status: CompletionStatus = CompletionStatus.DEFAULT,
) : InternalEvent

internal object MandatoryStopEvent : InternalEvent

internal object TerminateTreeEvent : InternalEvent

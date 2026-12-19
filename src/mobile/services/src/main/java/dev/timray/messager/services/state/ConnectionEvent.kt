package dev.timray.messager.services.state

import dev.timray.messager.services.events.AppEvent

sealed interface ConnectionEvent : AppEvent {
    object ConnectionLost : ConnectionCheckResult

    sealed interface ConnectionCheckResult : ConnectionEvent

    object ConnectionNotFound : ConnectionCheckResult

    object ConnectionConfirmed : ConnectionCheckResult
}

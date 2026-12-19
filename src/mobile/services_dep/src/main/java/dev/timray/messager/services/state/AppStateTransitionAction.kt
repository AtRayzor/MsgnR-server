package dev.timray.messager.services.state

interface AppStateTransitionAction {
    suspend fun run(state: AppState)
}

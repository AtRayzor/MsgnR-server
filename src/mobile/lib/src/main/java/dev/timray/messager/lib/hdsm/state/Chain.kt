package dev.timray.messager.lib.hdsm.state

sealed interface Link: State

sealed interface InitialLink: Link
sealed interface FinalLink: Link


sealed interface Chain: SuperState {
    val initial: InitialLink
    val final: FinalLink
    val sequence: Sequence<State>
}
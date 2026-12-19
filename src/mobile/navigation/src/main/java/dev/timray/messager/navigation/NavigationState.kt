package dev.timray.messager.navigation

data class NavigationState(
    val activeGroupKey: GroupKey,
    val backstack: List<DestinationNavKeyBase>,
    val activeNavKey: DestinationNavKeyBase,
)

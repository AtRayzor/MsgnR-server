package dev.timray.messager.navigation

data class GroupNavigationState<K : GroupKey>(
    val groupKey: K,
    val backstack: List<DestinationNavKey<K>>,
    val activeNavKey: DestinationNavKey<K>,
) {
    companion object {
        fun <K : GroupKey> create(
            navigatorKey: K,
            initialScreenKey: DestinationNavKey<K>,
        ) = GroupNavigationState(
            groupKey = navigatorKey,
            backstack = listOf(initialScreenKey),
            activeNavKey = initialScreenKey,
        )
    }
}

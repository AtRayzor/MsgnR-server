package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey

interface DestinationNavKeyBase : NavKey {
    val groupKey: GroupKey
}

interface GroupHostNavKeyBase : NavKey {
    val hostedGroup: GroupKey
}

interface DestinationNavKey<out K : GroupKey> : DestinationNavKeyBase {
    override val groupKey: K
}

interface GroupDestinationNavKey<out K : GroupKey, out G : GroupKey> :
    DestinationNavKey<K>,
    GroupHostNavKeyBase {
    override val hostedGroup: G
}

interface InitializableDestinationNavKey<out K : GroupKey, out G : GroupKey> :
    GroupDestinationNavKey<K, G> {
    val initialDestination: DestinationNavKey<G>?
}

package dev.timray.messager.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.DestinationNavKeyBase
import dev.timray.messager.navigation.getLocalNavigatorForBase

@Composable
fun RedirectView(target: DestinationNavKeyBase) {
    val navigator = getLocalNavigatorForBase(target)

    LaunchedEffect(target, navigator) {
        navigator.replaceCurrent(target as DestinationNavKey<*>)
    }
}

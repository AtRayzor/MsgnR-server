package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import dev.timray.messager.navigation.destinations.AppNavDestination

class LocalUserInfoDecorator<T : Any>(
    onPop: (key: Any) -> Unit = { },
    decorate: @Composable ((entry: NavEntry<T>) -> Unit) = { entry ->
        val viewModel = hiltViewModel<MainViewModel>()
        val mainState by viewModel.state.collectAsState()
        val userInfo = mainState.getOnboardedUserInfoOrNull()

        if (userInfo != null) {
            CompositionLocalProvider(localUserInfo provides userInfo) {
                entry.Content()
            }
        }
    }
) : NavEntryDecorator<T>(onPop, decorate)

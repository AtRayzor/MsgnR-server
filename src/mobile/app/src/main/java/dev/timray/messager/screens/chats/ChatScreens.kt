package dev.timray.messager.screens.chats

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.locationEntry

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.chatScreens() {
    locationEntry<AppNavDestination.ChatList>(
        backStackKey = AppBackStackKey
    ) {
        ChatList()
    }

    entry<AppNavDestination.ActiveChat> { key ->
        ActiveChat(key)
    }


    locationEntry<AppNavDestination.NewChat>(backStackKey = AppBackStackKey) {
        NewChat()
    }

    locationEntry<AppNavDestination.NewGroupChat>(backStackKey = AppBackStackKey) {
        NewGroupChat()
    }


    locationEntry<AppNavDestination.Menu>(
        backStackKey = AppBackStackKey,
    ) {
        Menu()
    }
}

@Composable
fun ActiveChatLayout(
    modifier: Modifier = Modifier,
    gap: Dp = 0.dp,
    input: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                input()
            }
        }
    }
}


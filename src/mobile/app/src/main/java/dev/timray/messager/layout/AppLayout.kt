package dev.timray.messager.layout

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.localUserInfo
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.destinations.NavDestination


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLayout(
    floatingActionButton: @Composable () -> Unit = {},
    topBarActions: @Composable RowScope.(AppNavDestination) -> Unit,
    bottomBar: @Composable RowScope.() -> Unit,
    content: @Composable () -> Unit
) {
    val userInfo = localUserInfo.currentOrThrow
    val destination = LocalNavLocation.currentOrThrow.destination
            as? AppNavDestination ?: error("Invalid route.")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MessageR") },
                navigationIcon = {
                    AvatarPlaceHolder(
                        displayName = userInfo.displayName,
                        size = AvatarSize.Medium
                    )
                },
                actions = { topBarActions(destination) },
            )
        },
        bottomBar = {
            NavigationBar {
                bottomBar()
            }
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = FabPosition.End,
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}
package dev.timray.messager.layout

import android.content.ClipData
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.localNavLocation
import dev.timray.messager.app.localNavigator
import dev.timray.messager.app.localUserInfo
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination


@Composable
fun RowScope.TopBarActions(destination: AppNavDestination) {
    val navigator = localNavigator.currentOrThrow

    IconButton(
        onClick = {
        }
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "more menu items"
        )
    }

    IconButton(
        onClick = {
            navigator.navigate {
                updateStack(AppBackStackKey) { push(AppNavDestination.Menu) }
            }
        }
    ) {
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = "more menu items"
        )
    }
}

@Composable
fun RowScope.BottomBarActions(destination: AppNavDestination) {

    NavigationBarItem(
        onClick = {},
        label = { Text("Chats") },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "chats"
            )
        },
        selected = destination is AppNavDestination.ChatList
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLayout(
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    val userInfo = localUserInfo.currentOrThrow
    val destination = localNavLocation.currentOrThrow.destination
            as? AppNavDestination ?: error("Invalid route.")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MessageR") },
                navigationIcon = {
                    AvatarPlaceHolder(
                        displayName = userInfo.displayName,
                        size = 32.dp
                    )
                },
                actions = { TopBarActions(destination) },
            )
        },
        bottomBar = {
            NavigationBar {
                BottomBarActions(destination)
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
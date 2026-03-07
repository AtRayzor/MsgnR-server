package dev.timray.messager.layout.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.LocalUserInfo
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.screens.chats.AppContentTitle
import dev.timray.messager.ui.theme.LocalColorScheme


@Composable
fun AppDoublePaneLayout(
    rightContent: (@Composable () -> Unit)? = null,
    leftContent: @Composable () -> Unit
) {
    val navigator = LocalNavigator.currentOrThrow

    AppLayoutTemplate {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(color = LocalColorScheme.current.background),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.widthIn(min = 220.dp, max = 360.dp),
            ) {
                AppLayoutTemplate(
                    topBar = { MainTopAppBar() },
                    floatingActionButton = { AppFab() },
                    bottomBar = { }
                ) {
                    leftContent()
                }
            }
            if (rightContent != null) {
                Box(modifier = Modifier.weight(1f)) {
                    AppContentLayout(
                        title = { AppContentTitle() },
                        onBackArrowClick = {
                            navigator.navigate {
                                updateStack(AppBackStackKey) {
                                    pop()
                                }
                            }
                        }
                    ) {
                        rightContent()
                    }
                }
            }
        }
    }
}

@Composable
fun SinglePaneAppLayout(
    showFab: Boolean = true,
    content: @Composable () -> Unit
) {
    AppLayoutTemplate(
        topBar = { MainTopAppBar() },
        floatingActionButton = {
            if (showFab) {
                AppFab()
            }
        },
        content = content,
    )
}

@Composable
fun AppLayoutTemplate(
    floatingActionButton: @Composable () -> Unit = {},
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {
        AppBottomBar { BottomBarActions() }
    },
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = FabPosition.End,
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}

@Composable
fun RowScope.TopBarActions() {
    val navigator = LocalNavigator.currentOrThrow

    IconButton(
        onClick = {}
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

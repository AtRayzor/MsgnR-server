package dev.timray.messager.layout.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.timray.messager.layout.BottomBarActions
import dev.timray.messager.layout.LocalWindowSize
import dev.timray.messager.layout.WindowSize


@Composable
fun AppDoublePaneLayout(
    rightContent: (@Composable () -> Unit)? = null,
    leftContent: @Composable () -> Unit
) {
    Scaffold(
        bottomBar = { AppBottomBar { BottomBarActions() } }
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Box(
                        modifier = Modifier.sizeIn(maxWidth = 420.dp)
                    ) {
                        leftContent()
                    }

                    if (rightContent != null) {
                        Box(
                            modifier = Modifier.sizeIn(maxWidth = 900.dp)
                        ) {
                            rightContent()
                        }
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
    AppContentLayout(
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
fun AppContentLayout(
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable () -> Unit = {},
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {
        AppBottomBar { BottomBarActions() }
    },
    content: @Composable () -> Unit
) {
    val windowSize = LocalWindowSize.current

    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = {
            if (windowSize == WindowSize.Compact) {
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


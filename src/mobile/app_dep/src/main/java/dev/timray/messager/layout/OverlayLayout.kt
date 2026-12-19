package dev.timray.messager.layout

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.layout.chats.AppBottomBar

@Composable
fun SecondaryContentLayout(
    title: String,
    modifier: Modifier = Modifier,
    topActions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = { AppBottomBar { BottomBarActions() }},
    onBackArrowClick: () -> Unit = { },
    content: @Composable () -> Unit,
) {
    SecondaryContentLayout(
        modifier = modifier,
        title = { Text(title) },
        topActions = topActions,
        bottomBar = bottomBar,
        onBackArrowClick = onBackArrowClick,
        content = content,
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecondaryContentLayout(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    topActions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = { AppBottomBar { BottomBarActions() } },
    onBackArrowClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    SecondaryContentLayout(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = title,
                navigationIcon = {
                    IconButton(onClick = onBackArrowClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "back arrow"
                        )
                    }
                },
                actions = topActions
            )
        },
        bottomBar = bottomBar,
        content = content
    )
}

@Composable
fun SecondaryContentLayout(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = { },
    bottomBar: @Composable () -> Unit = { },
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            content()
        }
    }
}

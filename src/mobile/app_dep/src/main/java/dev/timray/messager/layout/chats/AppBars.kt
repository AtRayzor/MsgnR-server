package dev.timray.messager.layout.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme


@Composable
fun MainTopAppBar() {
    TopAppBarContent()
}

@Composable
fun AppBottomBar(content: @Composable RowScope.() -> Unit) {
    val theme = LocalTheme.current

    NavigationBar(
        containerColor = theme.colorScheme.secondaryContainer,
        contentColor = theme.colorScheme.onSecondaryContainer,
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarContent(
    onSearchButtonClick: () -> Unit = { }
) {
    val userInfo = LocalFullyAuthorizedUserInfo.currentOrThrow
    val navigator = LocalNavigator.currentOrThrow
    TopAppBar(
        title = { Text("MessageR") },
        navigationIcon = {
            IconButton(
                onClick = {
                    navigator.navigate {
                        updateStack {
                            it.push(ChatNavDestinationKey.Menu)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "menu",
                )
            }
        },
        actions = {
            IconButton(onClick = { onSearchButtonClick() }) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "search"
                )
            }
            IconButton(onClick = {}) {
                Avatar(displayName = userInfo.displayName, source = userInfo.avatarPhoto)
            }
        },
    )
}


@Composable
fun NewTopAppBar(

    title: String,
    avatar: @Composable () -> Unit = { AccountMenu() },
    actions: @Composable RowScope.() -> Unit = {},
    search: @Composable () -> Unit = {},
    enableBack: Boolean,
) {
    val navigator = LocalNavigator.currentOrThrow
    val onBack: (() -> Unit)? = remember(enableBack) {
        if (enableBack) ({
            navigator.navigate { updateStack { it.dropLast() } }
        }) else null
    }

    NewTopAppBar(
        title = title,
        avatar = avatar,
        search = search,
        actions = actions,
        onBack = onBack,
    )
}

@Composable
fun NewTopAppBar(
    title: String,
    avatar: @Composable () -> Unit = { AccountMenu() },
    actions: @Composable RowScope.() -> Unit = {},
    search: @Composable () -> Unit = {},
    onBack: (() -> Unit)? = null,
) {
    val theme = LocalTheme.current
    val typography = theme.typography
    val surfaceColor =
        if (onBack == null) theme.colorScheme.surface else theme.palettes.secondary.l95

    Column(
        modifier = Modifier
            .background(color = surfaceColor)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.defaultMinSize(minHeight = 72.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        tint = theme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
            Box { avatar() }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                title,
                style = typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = theme.colorScheme.primary
            )
            Spacer(modifier = Modifier.weight(1f))
            CompositionLocalProvider(LocalContentColor provides theme.colorScheme.primary) {
                Row { actions() }
            }
        }
        search()
    }
}

@Preview
@Composable
private fun Prev() {
    MessageRTheme {
        NewTopAppBar(
            title = "",
            avatar = {
                Avatar(displayName = "Jack")
            },
            actions = {
                Icon(imageVector = Icons.Outlined.Camera, contentDescription = null)
            })
    }
}

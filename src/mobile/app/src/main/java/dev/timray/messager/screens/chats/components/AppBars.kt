package dev.timray.messager.screens.chats.components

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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.model.getFallbackColor
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme

@Composable
fun MainTopAppBar() {
    TopAppBarContent()
}

@Composable
fun RowScope.BottomBarActions() {
    val theme = LocalTheme.current
    val sharedNavigator = getSharedNavigator(AppGroupKey)
    val navState by sharedNavigator.navigationStateFlow.collectAsStateWithLifecycle()
    val key = navState.activeNavKey

    NavigationBarItem(
        colors =
            NavigationBarItemColors(
                selectedIconColor = theme.colorScheme.onPrimary,
                selectedTextColor = theme.colorScheme.primary,
                selectedIndicatorColor = theme.colorScheme.primary,
                unselectedIconColor = theme.colorScheme.onSecondaryContainer,
                unselectedTextColor = theme.colorScheme.onSecondaryContainer,
                disabledIconColor = theme.colorScheme.outlineVariant,
                disabledTextColor = theme.colorScheme.outlineVariant,
            ),
        onClick = {
            sharedNavigator.navigate(ChatScreensKey)
        },
        label = { Text("Chats") },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "chats",
            )
        },
        selected = key is ChatScreensKey,
    )

    NavigationBarItem(
        onClick = { sharedNavigator.navigate(AddressBookScreensKey.default()) },
        label = { Text("Contacts") },
        icon = {
            Icon(
                imageVector = Icons.Outlined.Contacts,
                contentDescription = null,
            )
        },
        selected = key is AddressBookScreensKey,
    )

    NavigationBarItem(
        onClick = {
        },
        label = { Text("Calls") },
        icon = {
            Icon(
                imageVector = Icons.Outlined.Phone,
                contentDescription = null,
            )
        },
        selected = false,
    )
}

@Composable
fun AppBottomBar(content: @Composable RowScope.() -> Unit) {
    val theme = LocalTheme.current

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = theme.colorScheme.secondaryContainer,
        contentColor = theme.colorScheme.onSecondaryContainer,
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarContent(onSearchButtonClick: () -> Unit = { }) {
    val userInfo = LocalFullyAuthorizedUserInfo.current
    TopAppBar(
        title = { Text("MessageR") },
        navigationIcon = {
            IconButton(
                onClick = {
                    // TODO: Add menu navigation
                },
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
                    contentDescription = "search",
                )
            }
            IconButton(onClick = {}) {
                Avatar(
                    displayName = userInfo.displayName,
                    source = userInfo.avatarPhoto,
                    fallbackColor = userInfo.getFallbackColor(),
                )
            }
        },
    )
}

@Composable
fun TopAppBar(
    title: String,
    avatar: @Composable () -> Unit = { AccountMenu() },
    actions: @Composable RowScope.() -> Unit = {},
    search: @Composable () -> Unit = {},
    enableBack: Boolean,
) {
    val navigator = getSharedNavigator()

    val onBack: (() -> Unit)? =
        remember(enableBack) {
            if (enableBack) {
                (
                    {
                        navigator.pop()
                    }
                )
            } else {
                null
            }
        }

    TopAppBar(
        title = title,
        avatar = avatar,
        search = search,
        actions = actions,
        onBack = onBack,
    )
}

@Composable
fun TopAppBar(
    title: String,
    avatar: @Composable () -> Unit = { AccountMenu() },
    actions: @Composable RowScope.() -> Unit = {},
    search: (@Composable () -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    val theme = LocalTheme.current
    val typography = theme.typography
    val surfaceColor =
        if (onBack == null) theme.colorScheme.surface else theme.palettes.secondary.l95

    Column(
        modifier =
            Modifier
                .background(color = surfaceColor)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (onBack != null) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        tint = theme.colorScheme.primary,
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
                color = theme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.weight(1f))
            CompositionLocalProvider(LocalContentColor provides theme.colorScheme.primary) {
                Row { actions() }
            }
        }

        if (search != null) {
            Box {
                search()
            }
        }
    }
}

@Preview
@Composable
private fun Prev() {
    MessageRTheme {
        TopAppBar(
            title = "",
            avatar = {
                Avatar(displayName = "Jack", fallbackColor = Color.Blue)
            },
            actions = {
                Icon(imageVector = Icons.Outlined.Camera, contentDescription = null)
            },
        )
    }
}

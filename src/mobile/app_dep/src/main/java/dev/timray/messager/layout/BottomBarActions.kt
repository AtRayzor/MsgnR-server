package dev.timray.messager.layout

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalNavLocation
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme

@Composable
fun RowScope.BottomBarActions() {
    val navigator = LocalNavigator.currentOrThrow
    val location = LocalNavLocation.currentOrThrow
    val userResourceId = LocalFullyAuthorizedUserInfo.currentOrThrow.resourceId
    val theme = LocalTheme.current

    NavigationBarItem(
        colors = NavigationBarItemColors(
            selectedIconColor = theme.colorScheme.onPrimary,
            selectedTextColor = theme.colorScheme.primary,
            selectedIndicatorColor = theme.colorScheme.primary,
            unselectedIconColor = theme.colorScheme.onSecondaryContainer,
            unselectedTextColor = theme.colorScheme.onSecondaryContainer,
            disabledIconColor = theme.colorScheme.outlineVariant,
            disabledTextColor = theme.colorScheme.outlineVariant,
        ),
        onClick = {
            navigator.navigate {
                updateStack {
                    it.popToGroup(
                        groupKey = AppNavEntryGroup.Chats,
                        fallbackKey = ChatNavDestinationKey.ChatList(userResourceId)
                    )
                }
            }
        },
        label = { Text("Chats") },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = "chats"
            )
        },
        selected = location.groupKey == AppNavEntryGroup.Chats
    )

    NavigationBarItem(
        onClick = {
            navigator.navigate {
                updateStack {
                    it.popToGroup(
                        groupKey = AppNavEntryGroup.AddressBookNavEntryGroup,
                        fallbackKey = AddressBookNavDestinationKey.ContactsViewDestination
                    )
                }
            }
        },
        label = { Text("Contacts") },
        icon = {
            Icon(
                imageVector = Icons.Outlined.Contacts,
                contentDescription = null
            )
        },
        selected = location.groupKey == AppNavEntryGroup.SettingsNavEntryGroup
    )

    NavigationBarItem(
        onClick = {
            navigator.navigate {
                updateStack {
                    it.popToGroup(
                        groupKey = AppNavEntryGroup.AddressBookNavEntryGroup,
                        fallbackKey = AddressBookNavDestinationKey.ContactsViewDestination
                    )
                }
            }
        },
        label = { Text("Contacts") },
        icon = {
            Icon(
                imageVector = Icons.Outlined.Contacts,
                contentDescription = null
            )
        },
        selected = location.groupKey == AppNavEntryGroup.SettingsNavEntryGroup
    )
}

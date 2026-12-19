package dev.timray.messager.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.components.common.Tag
import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.layout.chats.AppContentLayout
import dev.timray.messager.layout.chats.NewTopAppBar
import dev.timray.messager.model.settings.PreferencesViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme

fun NavDestinationEntryProviderScope<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.Settings>.content() {
    layout { content ->
        AppContentLayout(
            topBar = {
                NewTopAppBar(
                    title = "Settings",
                    enableBack = true,
                )
            }
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                content()
            }
        }
    }

    entry {
        val viewModel =
            hiltViewModel<PreferencesViewModel, PreferencesViewModel.Factory> { factory ->
                factory.create(key.group)
            }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val preferences by viewModel.preferences.collectAsStateWithLifecycle()
        val theme = LocalTheme.current
        val navigator = LocalNavigator.currentOrThrow

        Column(
            modifier = Modifier.verticalScroll(state = rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SettingsUser(
                name = state.userState.name,
                email = state.userState.email,
                phoneNumber = state.userState.phoneNumber,
            )

            SettingsCard(
                title = "Account",
                titleIcon = Icons.Outlined.Person,
            ) {
                SettingsListItem(
                    "Phone number",
                    leadingIcon = Icons.Outlined.PhoneAndroid,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = {
                        navigator.navigate {
                            updateStack {
                                it.push(SettingsNavDestinationKey.Profile)
                                it.push(SettingsNavDestinationKey.ChangePhoneNumber)
                            }
                        }
                    }
                )

                SettingsListItem(
                    "Linked devices",
                    leadingIcon = Icons.Outlined.Devices,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = { }
                )

                SettingsListItem(
                    "Edit account",
                    leadingIcon = Icons.Outlined.AccountCircle,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = {
                        navigator.navigate {
                            updateStack {
                                it.push(SettingsNavDestinationKey.Profile)
                            }
                        }
                    }
                )
            }

            SettingsCard(
                title = "Appearance",
                titleIcon = Icons.Outlined.Palette,
            ) {
                SettingsListItem(
                    "Theme",
                    leadingIcon = if (!theme.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.LightMode,
                    trailingContent = { Tag(preferences.appearance.colorMode.name) },
                    onClick = { navigator.navigate { updateStack { it.push(SettingsNavDestinationKey.SetTheme) } } }
                )
            }

            SettingsCard(
                title = "Notification",
                titleIcon = Icons.Outlined.Notifications,
            ) {
                SettingsListItem(
                    "Message notifications",
                    trailingContent = {
                        Switch(
                            checked = preferences.notificationsPreferences.messageNotificationsEnabled,
                            onCheckedChange = {
                                val updated = preferences.notificationsPreferences.copy(
                                    messageNotificationsEnabled = it
                                )
                                viewModel.updateNotificationPreferences(updated)
                            })
                    },
                    onClick = { }
                )

                SettingsListItem(
                    "Group notifications",
                    trailingContent = {
                        Switch(
                            checked = preferences.notificationsPreferences.groupNotificationsEnabled,
                            onCheckedChange = {
                                val updated = preferences.notificationsPreferences.copy(
                                    groupNotificationsEnabled = it
                                )
                                viewModel.updateNotificationPreferences(updated)
                            })
                    },
                    onClick = { }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = { viewModel.signOut() },
                    colors = ButtonDefaults.textButtonColors()
                        .copy(contentColor = theme.colorScheme.error)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null
                    )
                    Text(text = "Sign Out")
                }
            }

        }
    }
}


private data class SettingsCardColors(
    val titleContent: Color,
    val itemContent: Color,
)

@Composable
private fun rememberSettingCardColors(): SettingsCardColors {
    val theme = LocalTheme.current
    return if (!theme.isDarkTheme)
        SettingsCardColors(
            titleContent = theme.colorScheme.primary,
            itemContent = theme.colorScheme.onSurfaceVariant
        )
    else
        SettingsCardColors(
            titleContent = theme.colorScheme.onSurface,
            itemContent = theme.colorScheme.onSurfaceVariant
        )
}


@Composable
fun SettingsUser(
    name: String,
    email: String,
    phoneNumber: String,
    modifier: Modifier = Modifier,
    photoSrc: PhotoInfo? = null,
) {
    val theme = LocalTheme.current
    val containerColor =
        if (!theme.isDarkTheme) theme.colorScheme.secondaryContainer
        else theme.colorScheme.surfaceContainerLow
    val titleColor =
        if (!theme.isDarkTheme) theme.colorScheme.onSecondaryContainer
        else theme.colorScheme.onSurface
    val contentColor =
        if (!theme.isDarkTheme) theme.colorScheme.onSecondaryFixedVariant
        else theme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors()
            .copy(containerColor = containerColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                Avatar(displayName = name, source = photoSrc, size = AvatarSize.XLarge)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        name,
                        style = theme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = titleColor
                        )
                    )

                    Column(
                        modifier = Modifier.padding(start = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            email,
                            style = theme.typography.labelLarge.copy(color = contentColor)
                        )
                        Text(
                            phoneNumber,
                            style = theme.typography.labelLarge.copy(color = contentColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsListItem(
    label: String,
    onClick: () -> Unit,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector,
    modifier: Modifier = Modifier,
    tonalElevation: Dp = ListItemDefaults.Elevation,
    shadowElevation: Dp = ListItemDefaults.Elevation,
) {
    val theme = LocalTheme.current

    SettingsListItem(
        modifier = modifier,
        label = label,
        onClick = onClick,
        leadingIcon = leadingIcon,
        trailingContent = {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = theme.palettes.neutralVariant.l60
            )
        },
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
    )
}

@Composable
fun SettingsListItem(
    label: String,
    onClick: () -> Unit,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {},
    tonalElevation: Dp = ListItemDefaults.Elevation,
    shadowElevation: Dp = ListItemDefaults.Elevation,
) {
    SettingsListItem(
        modifier = modifier,
        label = label,
        onClick = onClick,
        leadingContent = {
            Icon(imageVector = leadingIcon, contentDescription = null)
        },
        trailingContent = trailingContent,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
    )
}

@Composable
fun SettingsListItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit = {},
    trailingContent: @Composable () -> Unit = { },
    tonalElevation: Dp = ListItemDefaults.Elevation,
    shadowElevation: Dp = ListItemDefaults.Elevation,
) {
    val theme = LocalTheme.current
    val baseModifier = modifier.clickable(onClick = onClick)

    ListItem(
        modifier = baseModifier then modifier,
        headlineContent = { Text(label) },
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors()
            .copy(containerColor = theme.colorScheme.surfaceContainer),
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
    )
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    title: String,
    titleIcon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalTheme.current

    SettingsCard(
        modifier = modifier,
        title = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = titleIcon,
                contentDescription = null,
            )
            Text(
                title.uppercase(),
                style = theme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        content = content,
    )
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    title: @Composable RowScope.() -> Unit,
    colors: SettingsCardColors = rememberSettingCardColors(),
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalTheme.current

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors().copy(containerColor = theme.colorScheme.surfaceContainer)
    ) {
        Box(
            modifier =
                Modifier
                    .padding(horizontal = 12.dp, vertical = 16.dp)
                    .fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalContentColor provides colors.titleContent) {
                            title()
                        }
                    }
                    HorizontalDivider(color = theme.colorScheme.outlineVariant)
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CompositionLocalProvider(LocalContentColor provides colors.itemContent) {
                        content()
                    }
                }
            }
        }
    }
}


@Preview
@Composable
private fun SettingsCardPreview() {
    MessageRTheme() {
        val theme = LocalTheme.current
        Box(
            modifier =
                Modifier
                    .background(color = theme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            SettingsCard(
                title = "Account",
                titleIcon = Icons.Outlined.Person,
            ) {
                SettingsListItem(
                    "Phone number",
                    leadingIcon = Icons.Outlined.PhoneAndroid,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = { }
                )

                SettingsListItem(
                    "Linked devices",
                    leadingIcon = Icons.Outlined.Devices,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = { }
                )


                SettingsListItem(
                    "Edit account",
                    leadingIcon = Icons.Outlined.AccountCircle,
                    trailingIcon = Icons.Outlined.ChevronRight,
                    onClick = { }
                )
            }
        }
    }
}

@Preview
@Composable
private fun SettingsUserPreview() {
    MessageRTheme() {
        val theme = LocalTheme.current
        Box(
            modifier =
                Modifier
                    .background(color = theme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            SettingsUser(
                name = "Jack Bauer",
                email = "jack.bauer@example.com",
                phoneNumber = "(215) 341-3012",
            )
        }
    }
}

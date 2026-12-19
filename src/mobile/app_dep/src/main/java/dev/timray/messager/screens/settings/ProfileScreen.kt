package dev.timray.messager.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.common.Avatar
import dev.timray.messager.components.common.AvatarSize
import dev.timray.messager.layout.profile.ProfileLayout
import dev.timray.messager.model.settings.ProfileViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

fun NavDestinationEntryProviderScope<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.Profile>.content() {
    layout { content ->
        ProfileLayout(content = content)
    }

    entry {
        val typography = LocalTypography.current
        val colorScheme = LocalColorScheme.current
        val navigator = LocalNavigator.currentOrThrow
        val userInfo = LocalFullyAuthorizedUserInfo.currentOrThrow
        val viewModel = hiltViewModel<ProfileViewModel, ProfileViewModel.Factory> { factory ->
            factory.create(key.group)
        }
        val state by viewModel.state.collectAsStateWithLifecycle()

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.verticalScroll(
                    state = rememberScrollState()
                )
            ) {
                UserDisplay()
                Column {
                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text("Email") },
                        supportingContent = { Text(state.email) },
                        trailingContent = {
                            IconButton(onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(
                                            SettingsNavDestinationKey.ChangeEmail
                                        )
                                    }
                                }
                            }) {
                                Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))

                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text("Phone number") },
                        supportingContent = { Text("(215) 341-3041") },
                        trailingContent = {
                            IconButton(onClick = {
                                navigator.navigate { updateStack { it.push(SettingsNavDestinationKey.ChangePhoneNumber) } }
                            }) {
                                Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))

                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text("Name") },
                        supportingContent = {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                            ) {

                                Row(
                                    modifier = Modifier.sizeIn(minHeight = 32.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "First",
                                        style = typography.labelLarge.copy(color = colorScheme.primary)
                                    )
                                    Text(state.givenName, style = typography.labelMedium)
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.sizeIn(minHeight = 32.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Last",
                                        style = typography.labelLarge.copy(color = colorScheme.primary)
                                    )
                                    Text(state.familyName, style = typography.labelMedium)
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        },
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    navigator.navigate {
                                        updateStack {
                                            it.push(
                                                SettingsNavDestinationKey.NameChange
                                            )
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null
                                )
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))

                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text("Display name") },
                        supportingContent = { Text(state.displayName) },
                        trailingContent = {
                            IconButton(onClick = {}) {
                                Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))

                    ListItem(
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null
                            )
                        },
                        headlineContent = { Text("Birthdate") },
                        supportingContent = { Text("03/02/1971") },
                        trailingContent = {
                            IconButton(onClick = { }) {
                                Icon(imageVector = Icons.Outlined.Edit, contentDescription = null)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    leadingContent: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    val typography = LocalTypography.current
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Column() {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                leadingContent()
                Text(title, style = typography.bodyLarge)
            }
            Column(modifier = Modifier.padding(start = 32.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ProfileItem(
    icon: ImageVector,
    label: String? = null,
    content: String
) {
    Row(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)) {
        Text(content)
    }
}

@Composable
private fun ColumnScope.UserDisplay() {
    val navigator = LocalNavigator.currentOrThrow
    val userInfo = LocalFullyAuthorizedUserInfo.currentOrThrow

    Column(
        modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Avatar(
            displayName = userInfo.displayName,
            size = AvatarSize.XLarge,
            source = userInfo.avatarPhoto
        )
        TextButton(
            onClick = {
                navigator.navigate { updateStack { it.push(SettingsNavDestinationKey.UploadAvatar) } }
            }
        ) {
            Text("Update photo")
        }
    }
}
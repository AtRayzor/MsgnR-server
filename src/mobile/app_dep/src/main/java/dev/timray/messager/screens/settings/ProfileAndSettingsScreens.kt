package dev.timray.messager.screens.settings

import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.metadata
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.NameTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.components.accounts.PhoneNumberTextField
import dev.timray.messager.core.settings.SelectedColorMode
import dev.timray.messager.media.rememberCameraLauncher
import dev.timray.messager.media.rememberPickVisualMediaLauncher
import dev.timray.messager.media.rememberRequestPermissionLauncher
import dev.timray.messager.model.settings.PreferencesViewModel
import dev.timray.messager.model.settings.UpdateCredentialsViewModel
import dev.timray.messager.model.settings.UpdateProfileViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.DialogContentKey
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey
import dev.timray.messager.services.AvatarUploadViewModel
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

fun NavDestinationProviderScope.profileAndSettingsScreens() {

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.Profile> { content() }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.ChangeEmail>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) {
        layout { content ->
            val navigator = LocalNavigator.currentOrThrow

            val viewModel =
                hiltViewModel<UpdateCredentialsViewModel, UpdateCredentialsViewModel.Factory> { factory ->
                    factory.create(key)
                }

            ProfileCommandDialogLayout(
                title = "Update email",
                onSubmit = { viewModel.submitEmail() },
                onCancel = { navigator.navigate { updateStack { it.dropLast() } } },
            ) {
                content()
            }
        }

        entry {
            val viewModel =
                hiltViewModel<UpdateCredentialsViewModel, UpdateCredentialsViewModel.Factory> { factory ->
                    factory.create(key)
                }
            val state by viewModel.state.collectAsStateWithLifecycle()

            EmailTextField(
                label = "Email",
                value = state.email.current,
                onChange = { viewModel.updateEmail(it) })
        }
    }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.ChangePassword>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) {
        layout { content ->
            val navigator = LocalNavigator.currentOrThrow

            val viewModel =
                hiltViewModel<UpdateCredentialsViewModel, UpdateCredentialsViewModel.Factory> { factory ->
                    factory.create(key)
                }

            ProfileCommandDialogLayout(
                title = "Change password",
                onSubmit = { viewModel.submitPassword() },
                onCancel = { navigator.navigate { updateStack { it.dropLast() } } },
            ) {
                content()
            }
        }

        entry {
            val viewModel =
                hiltViewModel<UpdateCredentialsViewModel, UpdateCredentialsViewModel.Factory> { factory ->
                    factory.create(key)
                }
            val state by viewModel.state.collectAsStateWithLifecycle()

            PasswordTextField(
                label = "Password",
                value = state.password,
                onChange = { viewModel.updatePassword(it) })
            PasswordTextField(
                label = "Repeated password",
                value = state.repeatedPassword,
                onChange = { viewModel.updateRepeatedPassword(it) })
        }
    }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.NameChange>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) {
        layout { content ->
            val navigator = LocalNavigator.currentOrThrow

            val viewModel =
                hiltViewModel<UpdateProfileViewModel, UpdateProfileViewModel.Factory> { factory ->
                    factory.create(key)
                }

            ProfileCommandDialogLayout(
                title = "Name  change",
                onSubmit = { viewModel.submit() },
                onCancel = { navigator.navigate { updateStack { it.dropLast() } } },
            ) {
                content()
            }
        }

        entry {
            val viewModel =
                hiltViewModel<UpdateProfileViewModel, UpdateProfileViewModel.Factory> { factory ->
                    factory.create(key)
                }
            val state by viewModel.state.collectAsStateWithLifecycle()

            NameTextField(
                label = "FirstName",
                value = state.givenName.current,
                onChange = {
                    viewModel.updateName(
                        givenName = it,
                        familyName = state.familyName.current
                    )
                })
            NameTextField(label = "Last name", value = state.familyName.current)
        }
    }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.Settings>(
        viewModelScopeKey = AppNavEntryGroup.SettingsNavEntryGroup,
    ) { content() }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.SetTheme>(
        viewModelScopeKey = AppNavEntryGroup.SettingsNavEntryGroup,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) {

        layout { content ->
            val navigator = LocalNavigator.currentOrThrow

            ProfileCommandDialogLayout(
                title = "Select theme",
                onCancel = { navigator.navigate { updateStack { it.dropLast() } } },
            ) {
                content()
            }
        }

        entry {
            val viewModel = hiltViewModel<PreferencesViewModel, PreferencesViewModel.Factory> { factory ->
                factory.create(key.group)
            }
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            val options = listOf(
                SelectedColorMode.System,
                SelectedColorMode.Light,
                SelectedColorMode.Dark
            )

            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach {
                    val isSelected = it == preferences.appearance.colorMode
                    Row(
                        modifier = Modifier.selectable(
                            onClick = {
                                val updated = preferences.appearance.copy(colorMode = it)
                                viewModel.updateAppearance(updated)
                            },
                            selected = isSelected
                        )
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        Text(it.name)
                    }
                }
            }

        }
    }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.ChangePhoneNumber>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) {
        layout { content ->
            val navigator = LocalNavigator.currentOrThrow

            val viewModel =
                hiltViewModel<UpdateProfileViewModel, UpdateProfileViewModel.Factory> { factory ->
                    factory.create(key)
                }

            ProfileCommandDialogLayout(
                title = "Change phone number",
                onSubmit = { viewModel.submit() },
                onCancel = { navigator.navigate { updateStack { it.dropLast() } } },
            ) {
                content()
            }
        }

        entry {
            val viewModel =
                hiltViewModel<UpdateProfileViewModel, UpdateProfileViewModel.Factory> { factory ->
                    factory.create(key)
                }

            PhoneNumberTextField(
                label = "Phone number",
                onChange = { viewModel.updatePhoneNumber(it) })
        }
    }

    destination<AppNavEntryGroup.SettingsNavEntryGroup, SettingsNavDestinationKey.UploadAvatar> {
        entry {
            val context = LocalContext.current
            val navigator = LocalNavigator.currentOrThrow
            val viewModel =
                hiltViewModel<AvatarUploadViewModel, AvatarUploadViewModel.Factory> { factory ->
                    factory.create()
                }
            val state by viewModel.imageState.collectAsStateWithLifecycle()

            val permissionLauncher = rememberRequestPermissionLauncher {
                if (!it) return@rememberRequestPermissionLauncher
                viewModel.handlePermissionGranted(context)
            }

            val cameraLauncher = rememberCameraLauncher {
                if (!it) return@rememberCameraLauncher
                viewModel.handleImageSaved(context)
            }

            val pickVisualMediaLauncher = rememberPickVisualMediaLauncher { uri ->
                viewModel.handlePickImage(uri, context)
            }
            val image = state.items.last()

            val bitmap = image.bitmap

            LaunchedEffect(image.uri) {
                image.uri.let {
                    it ?: return@LaunchedEffect
                    cameraLauncher.launch(it)
                }
            }


            ProfileCommandDialog(
                title = "Upload profile photo",
                actions = {
                    ProfileDialogActions(
                        onSubmit = { viewModel.submitImages() },
                        onCancel = {
                            navigator.navigate { updateStack { it.dropLast() } }
                        }
                    )
                }
            ) {
                Column() {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                permissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        ) {
                            Text("Take photo")
                        }

                        Button(
                            onClick = {
                                val request =
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                pickVisualMediaLauncher.launch(request)
                            },
                        ) {
                            Text("Select photo")
                        }
                    }

                    Box(modifier = Modifier.size(50.dp)) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCommandDialog(
    title: String,
    modifier: Modifier = Modifier,
    supportText: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit
) {
    val navigator = LocalNavigator.currentOrThrow
    val typography = LocalTypography.current
    val colorScheme = LocalColorScheme.current

    Dialog(
        onDismissRequest = {
            navigator.navigate { updateStack { it.dropLast() } }
        }
    ) {
        Box(
            modifier = Modifier
                .clip(shape = ShapeDefaults.Medium)
                .background(color = colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Column() {
                    Text(title, style = typography.headlineSmall)
                    if (supportText != null) {
                        Text(
                            supportText,
                            style = typography.bodySmall.copy(color = colorScheme.onSurfaceVariant)
                        )
                    }
                }
                Box() {
                    content()
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    actions()
                }
            }
        }
    }
}

@Composable
private fun ProfileCommandDialogLayout(
    title: String,
    supportText: String? = null,
    submitEnabled: Boolean = false,
    submitButtonText: String = "Submit",
    onSubmit: () -> Unit = { },
    onCancel: () -> Unit = { },
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = LocalColorScheme.current
    val typography = LocalTypography.current
    Column(
        modifier = Modifier
            .background(color = colorScheme.surface)
            .widthIn(min = 320.dp, max = 600.dp)
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = typography.headlineLarge)

            if (supportText != null) {
                Text(
                    supportText,
                    style = typography.bodyLarge.copy(color = colorScheme.onSurfaceVariant)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            content()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Spacer(modifier = Modifier.weight(1f))
            ProfileDialogActions(
                submitButtonText = submitButtonText,
                onSubmit = onSubmit,
                onCancel = onCancel,
                submitEnabled = submitEnabled,
            )
        }
    }
}

@Composable
private fun RowScope.ProfileDialogActions(
    onSubmit: () -> Unit = { },
    onCancel: () -> Unit = { },
    submitButtonText: String = "Submit",
    submitEnabled: Boolean = false,
) {
    TextButton(
        onClick = onCancel
    ) {
        Text("Cancel")
    }
    Button(onClick = onSubmit, enabled = submitEnabled) {
        Text(submitButtonText)
    }
}


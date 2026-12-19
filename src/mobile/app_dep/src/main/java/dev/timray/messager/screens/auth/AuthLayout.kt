package dev.timray.messager.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.core.accounts.RegistrationStage
import dev.timray.messager.core.accounts.SignInStage
import dev.timray.messager.model.ErrorMessage
import dev.timray.messager.model.auth.RegistrationScreenViewModel
import dev.timray.messager.model.auth.SignInScreenViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AuthNavDestinationKey
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.utils.NotificationSeverity
import kotlinx.coroutines.flow.SharedFlow


@Composable
fun AuthLayout(
    title: String,
    subtitle: String? = null,
    errorFlowSource: (() -> SharedFlow<ErrorMessage<AuthNavDestinationKey<AuthNavEntryGroup>>>)? = null,
    onErrorDismissed: () -> Unit = { },
    actions: @Composable ColumnScope.() -> Unit = { },
    content: @Composable ColumnScope.() -> Unit,
) {
    val navigator = LocalNavigator.currentOrThrow
    val snackbarHostState = remember { SnackbarHostState() }
    val theme = LocalTheme.current

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier
                        .sizeIn(maxWidth = 600.dp)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        if (!subtitle.isNullOrEmpty()) {
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = theme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Column(
                        modifier =
                            Modifier.verticalScroll(state = rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(40.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            content()
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            actions()
                        }
                    }
                }
            }

        }
    }

    LaunchedEffect(snackbarHostState, errorFlowSource) {
        errorFlowSource ?: return@LaunchedEffect
        errorFlowSource().collect { msg ->
            val headline = when (msg.sourceKey) {
                is RegistrationNavDestinationKey -> "Registration failed"
                is SignInNavDestinationKey -> "Sign in failed"
            }

            navigator.navigate {
                updateStack {
                    it.push(
                        CommonNavDestinationKey.Notification(
                            severity = NotificationSeverity.ERROR,
                            headline = headline,
                            supportingText = msg.message,
                        )
                    )
                }
            }
        }
    }
}

fun NavDestinationEntryProviderScope<AuthNavEntryGroup.RegistrationNavEntryGroup, RegistrationNavDestinationKey>.registrationLayout() {
    layout { content ->

        val subtitle = when (key) {
            RegistrationNavDestinationKey.Identity -> "Identity"
            RegistrationNavDestinationKey.Notification -> "Registration successful"
            RegistrationNavDestinationKey.Password -> "Password"
            RegistrationNavDestinationKey.Verification -> "Verify email"
        }

        val viewModel = hiltViewModel<
                RegistrationScreenViewModel,
                RegistrationScreenViewModel.Factory
                > { factory -> factory.create(key.group) }
        val errorState = viewModel.rememberErrorState()

        AuthLayout(
            title = "Registration",
            subtitle = subtitle,
            errorFlowSource = { viewModel.errorNotificationFlow },
            onErrorDismissed = { viewModel.clearError() },
            actions = {
                when (key.stage) {
                    RegistrationStage.Identity -> {
                        AuthButton(
                            text = "Continue",
                            enabled = !errorState.hasEmailFieldError,
                            onClick = {
                                viewModel.submit()
                            }
                        )
                    }

                    RegistrationStage.Password -> {
                        AuthButton(
                            text = "Submit",
                            enabled = !errorState.hasPasswordError,
                            onClick = {
                                viewModel.submit()
                            }
                        )

                        AuthTextButton(
                            text = "Back",
                            onClick = {
                                viewModel.navigator.navigate { updateStack { it.dropLast() } }
                            }
                        )
                    }

                    else -> {}

                }

            },
            content = { content() }
        )
    }
}


fun NavDestinationEntryProviderScope<AuthNavEntryGroup.SignInNavEntryGroup, SignInNavDestinationKey>.signInLayout() {
    layout { content ->
        val subtitle = when (key) {
            SignInNavDestinationKey.Identity -> "Identity"
            SignInNavDestinationKey.Password -> "Password"
        }

        val viewModel =
            hiltViewModel<SignInScreenViewModel, SignInScreenViewModel.Factory> { factory ->
                factory.create()
            }
        val errorState = viewModel.rememberErrorState()

        AuthLayout(
            title = "Sign in",
            subtitle = subtitle,
            errorFlowSource = { viewModel.errorFlow },
            onErrorDismissed = { viewModel.clearError() },
            actions = {
                when (key.stage) {
                    SignInStage.Identity -> {
                        AuthButton(
                            text = "Continue",
                            enabled = !errorState.hasEmailFieldError,
                            onClick = {
                                viewModel.submit()
                            },
                        )

                        AuthTextButton(
                            text = "Register",
                            onClick = {
                                viewModel.navigator.navigate {
                                    updateStack {
                                        it.push(
                                            RegistrationNavDestinationKey.Identity
                                        )
                                    }
                                }
                            }
                        )
                    }

                    SignInStage.Password -> {
                        AuthButton(
                            text = "Submit",
                            enabled = !errorState.hasPasswordFieldError,
                            onClick = { viewModel.submit() },
                        )

                        AuthFilledTonalButton(
                            text = "Back",
                            onClick = {

                                viewModel.navigator.navigate {
                                    updateStack {
                                        it.dropLast()
                                    }
                                }
                            }
                        )
                    }
                }
            },
        ) {
            content()
        }
    }
}

private val authButtonModifier = Modifier.fillMaxWidth()

@Composable
fun AuthButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Button(
        modifier = authButtonModifier,
        onClick = onClick,
        enabled = enabled,
    ) {
        Text(text)
    }
}

@Composable
fun AuthFilledTonalButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        modifier = authButtonModifier,
        onClick = onClick,
        enabled = enabled,
    ) {
        Text(text)
    }
}

@Composable
fun AuthTextButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    TextButton(
        modifier = authButtonModifier,
        onClick = onClick,
        enabled = enabled,
    ) {
        Text(text)
    }
}

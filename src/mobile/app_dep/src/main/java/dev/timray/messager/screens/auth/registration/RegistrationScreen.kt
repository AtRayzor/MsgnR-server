package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.metadata
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.EmailVerification
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.model.auth.RegistrationScreenViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AuthContent
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.LandingScreenDestinationKey
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import dev.timray.messager.screens.auth.registrationLayout


fun NavDestinationProviderScope.registrationScreens() {
    destination<AuthNavEntryGroup.RegistrationNavEntryGroup, RegistrationNavDestinationKey.Identity>(
        viewModelScopeKey = AuthNavEntryGroup.RegistrationNavEntryGroup,
        additionalMetadata = metadata {
            put(ContentTypeMetadataKey, AuthContent)
        }
    ) {

        registrationLayout()

        entry {
            val viewModel = hiltViewModel<
                    RegistrationScreenViewModel,
                    RegistrationScreenViewModel.Factory
                    > { factory -> factory.create(key.group) }
            val state = viewModel.rememberIdentityState()

            EmailTextField(
                value = state.email,
                label = "Email",
                isError = state.hasEmailError,
                errorText = state.emailError,
                onChange = { value -> viewModel.updateEmailField(value) },
                onNext = {
                    viewModel.submit()
                },
                enableNextAction = !state.hasEmailError
            )
        }
    }

    destination<AuthNavEntryGroup.RegistrationNavEntryGroup, RegistrationNavDestinationKey.Password>(
        viewModelScopeKey = AuthNavEntryGroup.RegistrationNavEntryGroup,
        metadata { put(ContentTypeMetadataKey, AuthContent) }
    ) { key ->

        registrationLayout()

        entry {
            val viewModel = hiltViewModel<
                    RegistrationScreenViewModel,
                    RegistrationScreenViewModel.Factory
                    > { factory -> factory.create(key.group) }
            val passwordState = viewModel.rememberPasswordState()

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PasswordTextField(
                        label = "Password",
                        value = passwordState.password,
                        onChange = { viewModel.updatePassword(it) },
                        isError = passwordState.passwordFieldHasError,
                        errorText = passwordState.passwordError,
                    )

                    PasswordTextField(
                        label = "Repeat password",
                        value = passwordState.repeatedPassword,
                        onChange = { viewModel.updateRepeatedPassword(it) },
                        isError = passwordState.repeatedPasswordFieldHasError,
                        errorText = passwordState.repeatedPasswordError,
                        enableDoneAction = passwordState.validationState.isValid,
                        onDone = { viewModel.submit() }
                    )
                }

                PasswordValidationDisplay(passwordState.validationState)
            }
        }
    }

    destination<AuthNavEntryGroup.RegistrationNavEntryGroup, RegistrationNavDestinationKey.Verification>(
        viewModelScopeKey = AuthNavEntryGroup.RegistrationNavEntryGroup,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AuthContent) }
    ) { key ->

        registrationLayout()

        entry {
            val viewModel = hiltViewModel<
                    RegistrationScreenViewModel,
                    RegistrationScreenViewModel.Factory
                    > { factory -> factory.create(key.group) }
            val email = viewModel.rememberRegistrationEmail()

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmailVerification(emailAddress = email)
            }
        }
    }

    destination<AuthNavEntryGroup.RegistrationNavEntryGroup, RegistrationNavDestinationKey.Notification>(
        viewModelScopeKey = AuthNavEntryGroup.RegistrationNavEntryGroup,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AuthContent) }
    ) { key ->

        registrationLayout()

        entry {
            val viewModel = hiltViewModel<
                    RegistrationScreenViewModel,
                    RegistrationScreenViewModel.Factory
                    > { factory -> factory.create(key.group) }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Success", style = MaterialTheme.typography.displaySmall)
                        Text("Your account has been created.  Sign in to complete the onboarding process.")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.navigator.navigate {
                                    updateStack {
                                        it.filterNoRegistrationKeys()
                                        it.push(SignInNavDestinationKey.Identity)
                                    }
                                }

                            }) {
                            Text("Sign in")
                        }
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.navigator.navigate {
                                    updateStack {
                                        it.filterNoRegistrationKeys()
                                        it.push(LandingScreenDestinationKey)
                                    }
                                }
                            }) {
                            Text("Return home")
                        }
                    }
                }
            }
        }
    }
}

private fun List<BaseNavDestinationKey>.filterNoRegistrationKeys() =
    filter { it.group !is AuthNavEntryGroup.RegistrationNavEntryGroup }
package dev.timray.messager.screens.auth.signin

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.metadata
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.model.auth.SignInScreenViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AuthContent
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import dev.timray.messager.screens.auth.signInLayout

fun NavDestinationProviderScope.signInScreens() {
    destination<AuthNavEntryGroup.SignInNavEntryGroup, SignInNavDestinationKey.Identity>(
        viewModelScopeKey = AuthNavEntryGroup.SignInNavEntryGroup,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AuthContent) },
    ) {

        signInLayout()

        entry {
            val viewModel =
                hiltViewModel<SignInScreenViewModel, SignInScreenViewModel.Factory> { factory ->
                    factory.create()
                }
            val state = viewModel.rememberSignInIdentityState()

            EmailTextField(
                label = "Email",
                value = state.email,
                isError = state.isError,
                errorText = state.emailError,
                enableNextAction = !state.isError,
                onChange = { viewModel.updateEmail(it) },
                onNext = { viewModel.submit() }
            )
        }
    }

    destination<AuthNavEntryGroup.SignInNavEntryGroup, SignInNavDestinationKey.Password>(
        viewModelScopeKey = AuthNavEntryGroup.SignInNavEntryGroup,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AuthContent) },
    ) {

        signInLayout()

        entry {
            val viewModel =
                hiltViewModel<SignInScreenViewModel, SignInScreenViewModel.Factory> { factory ->
                    factory.create()
                }
            val state = viewModel.rememberSignInPasswordState()

            PasswordTextField(
                label = "Password",
                value = state.password,
                isError = state.isError,
                errorText = state.passwordError,
                onChange = { viewModel.updatePassword(it) },
                onDone = {
                    if (!state.isError) {
                        viewModel.submit()
                    }
                },
                enableDoneAction = !state.isError
            )
        }
    }
}


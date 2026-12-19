package dev.timray.messager.screens.signin

import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.accounts.PasswordTextField
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.SignInGroupKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.timray.messager.navigation.getLocalNavigatorFor
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.signin.model.SignInCredentialsAsyncActions
import dev.timray.messager.screens.signin.model.SignInCredentialsIntent
import dev.timray.messager.screens.signin.model.SignInCredentialsViewModel
import dev.timray.messager.screens.signin.model.SignInNavGroupIntent
import dev.timray.messager.screens.signin.model.SignInNavGroupViewModel
import dev.timray.messager.screens.signin.model.getCurrentEmail
import dev.timray.messager.screens.signin.model.hasPasswordError
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<SignInGroupKey>>())
class SignInCredentialsView : ScreenView<SignInGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<SignInGroupKey>>.() -> Unit = {
        entry(SignInScreensKey.CredentialsStageKey) { key ->
            val viewModel = localViewModel<SignInGroupKey, SignInCredentialsViewModel>(key)
            val groupViewmodel = sharedViewModel<SignInNavGroupViewModel>(key.groupKey)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val currentEmail = groupViewmodel.getCurrentEmail()
            val navigator = getLocalNavigatorFor(key)

            SignInContentLayout(
                subtitle = "Credentials",
                actions = {
                    FilledTonalButton(onClick = {
                        viewModel.handle(SignInCredentialsIntent.GoBack)
                    }) {
                        Text("Back")
                    }
                    Button(onClick = {
                        viewModel.handle(SignInCredentialsIntent.Submit(currentEmail))
                    }) {
                        Text("Submit")
                    }
                },
            ) {

                PasswordTextField(
                    label = "Password",
                    value = state.password,
                    isError = state.hasPasswordError,
                    errorText = state.passwordError,
                    onChange = { value ->
                        viewModel.handle(SignInCredentialsIntent.UpdatePassword(value))
                    },
                    onDone = {
                        viewModel.handle(SignInCredentialsIntent.Submit(currentEmail))
                    },
                    enableDoneAction = !state.hasPasswordError,
                )
            }

            LaunchedEffect(Unit) {
                viewModel.asyncActionsFlow.collect { action ->
                    when (action) {
                        SignInCredentialsAsyncActions.GoBack -> {
                            navigator.pop()
                        }

                        SignInCredentialsAsyncActions.GoToNext -> {
                        }

                        is SignInCredentialsAsyncActions.PassTokens -> {
                            groupViewmodel.handle(SignInNavGroupIntent.SetTokens(action.dto))
                        }
                    }
                }
            }
        }
    }
}

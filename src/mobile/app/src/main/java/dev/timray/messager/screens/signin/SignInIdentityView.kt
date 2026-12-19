package dev.timray.messager.screens.signin

import android.util.Log
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.components.accounts.EmailTextField
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.SignInGroupKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.navigation.sharedViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.signin.model.SignInIdentityAsyncActions
import dev.timray.messager.screens.signin.model.SignInIdentityViewIntent
import dev.timray.messager.screens.signin.model.SignInIdentityViewModel
import dev.timray.messager.screens.signin.model.SignInNavGroupIntent
import dev.timray.messager.screens.signin.model.SignInNavGroupViewModel
import dev.timray.messager.screens.signin.model.hasEmailError
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.flow.receiveAsFlow

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<SignInGroupKey>>())
class SignInIdentityView : ScreenView<SignInGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<SignInGroupKey>>.() -> Unit = {
        entry(SignInScreensKey.IdentityStageKey) { key ->
            val viewModel = localViewModel<SignInGroupKey, SignInIdentityViewModel>(key)
            val groupViewModel = sharedViewModel<SignInNavGroupViewModel>(key.groupKey)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val navigator = getSharedNavigator(key.groupKey)

            SignInContentLayout(
                subtitle = "Identity",
                actions = {
                    Button(
                        enabled = !state.hasEmailError,
                        onClick = {
                            viewModel.handle(SignInIdentityViewIntent.Submit)
                        },
                    ) {
                        Text("Next")
                    }
                },
            ) {

                EmailTextField(
                    label = "Email",
                    value = state.email,
                    isError = state.hasEmailError,
                    errorText = state.emailError,
                    enableNextAction = !state.hasEmailError,
                    onChange = { value ->
                        Log.d("SignInIdentityView", "onChange called with value = \"$value\"")
                        viewModel.handle(SignInIdentityViewIntent.UpdateEmail(value))
                    },
                    onNext = { viewModel.handle(SignInIdentityViewIntent.Submit) },
                )
            }

            LaunchedEffect(Unit) {
                viewModel
                    .asyncActionsFlow
                    .collect { action ->
                        when (action) {
                            SignInIdentityAsyncActions.GoToNext -> {
                                navigator.navigate(SignInScreensKey.CredentialsStageKey)
                            }

                            is SignInIdentityAsyncActions.UpdateEmail -> {
                                groupViewModel.handle(
                                    SignInNavGroupIntent.UpdateEmail(action.email),
                                )
                            }
                        }
                    }
            }
        }
    }
}

package dev.timray.messager.screens.accounts.suspended

import android.annotation.SuppressLint
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.model.account.OnboardingScreenViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.AccountNavEntryGroup
import dev.timray.messager.screens.auth.AuthLayout

@SuppressLint("ComposableNaming")
@Composable
fun NavDestinationProviderScope.accountSuspendedScreen() {
    destination<AccountNavEntryGroup, AccountNavDestinationKey.AccountSuspendedNavDestination> {

        layout { content ->
            val viewModel = hiltViewModel<OnboardingScreenViewModel>()

            AuthLayout(
                title = "Create profile",
                actions = {
                    Button(onClick = { viewModel.submit() }) {
                        Text("Submit")
                    }
                }
            ) {
                content()
            }
        }

        entry {
            Text("Account Suspended Screen")
        }

    }
}
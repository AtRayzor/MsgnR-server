package dev.timray.messager.screens.accounts.verification

import android.annotation.SuppressLint
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.AccountNavEntryGroup

@SuppressLint("ComposableNaming")
@Composable
fun NavDestinationProviderScope.accountVerificationScreen() {
    destination<AccountNavEntryGroup, AccountNavDestinationKey.AccountVerificationNavDestination> {
        entry {
            Text("Account Verification Screen")
        }
    }
}


@Preview
@Composable
private fun Preview() {

}
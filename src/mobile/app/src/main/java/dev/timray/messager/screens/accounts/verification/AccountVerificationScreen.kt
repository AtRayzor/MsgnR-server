package dev.timray.messager.screens.accounts.verification

import android.annotation.SuppressLint
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.AccountNavDestination

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.accountVerificationScreen() {
    entry<AccountNavDestination.AccountVerificationNavDestination> {
        Text("Account Verification Screen")
    }
}
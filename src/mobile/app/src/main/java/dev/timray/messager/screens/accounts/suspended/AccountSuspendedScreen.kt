package dev.timray.messager.screens.accounts.suspended

import android.annotation.SuppressLint
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.AccountNavDestination

@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.accountSuspendedScreen(){
    entry<AccountNavDestination.AccountSuspendedNavDestination> {
        Text("Account Suspended Screen")
    }
}
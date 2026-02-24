package dev.timray.messager.screens.sections

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.AccountNavDestination

@SuppressLint("ComposableNaming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryProviderScope<NavKey>.appScreen() {
    entry<AccountNavDestination> {
        val viewModel = hiltViewModel<AppScreenViewModel>()
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("MessageR")
                    },
                    actions = {
                        IconButton(onClick = { viewModel.signOut() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out"
                            )
                        }
                    }
                )
            },
        ) { paddingValues ->
            Surface(modifier = Modifier.padding(paddingValues)) {
            }
        }
    }
}
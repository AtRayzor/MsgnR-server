package dev.timray.messager.screens.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.model.chats.AppScreensViewModel

@Composable
fun Menu() {
    val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
        factory.create()
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ListItem(
                modifier = Modifier
                    .clickable(enabled = true, onClick = { viewModel.requestSignOut() }),
                leadingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "sign out"
                    )
                },
                headlineContent = { Text("Sign out") },
            )
        }
    }
}
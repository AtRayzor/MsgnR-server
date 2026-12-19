package dev.timray.messager.screens.chats.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ChatPermissions(loadContacts: () -> Unit = { }) {
    val permLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                loadContacts()
            }
        }
    LaunchedEffect(Unit) { permLauncher.launch(Manifest.permission.READ_CONTACTS) }
}

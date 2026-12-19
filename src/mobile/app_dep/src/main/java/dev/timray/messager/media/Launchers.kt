package dev.timray.messager.media

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

@Composable
fun rememberRequestPermissionLauncher(onResult: (Boolean) -> Unit) =
    rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult = onResult
    )

@Composable
fun rememberCameraLauncher(onResult: (Boolean) -> Unit) =
    rememberLauncherForActivityResult(ActivityResultContracts.TakePicture(), onResult = onResult)

@Composable
fun rememberPickVisualMediaLauncher(onResult: (Uri?) -> Unit) =
    rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
        onResult = onResult
    )
@Composable
fun rememberPickMultipleVisualMediaLauncher(onResult: (List<Uri>) -> Unit) =
    rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = onResult
    )

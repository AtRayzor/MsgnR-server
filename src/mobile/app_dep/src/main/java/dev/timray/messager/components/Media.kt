package dev.timray.messager.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ShapeDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.components.chats.ChatInputTextField
import dev.timray.messager.media.rememberCameraLauncher
import dev.timray.messager.media.rememberRequestPermissionLauncher
import dev.timray.messager.ui.theme.LocalColorScheme

@Composable
fun CameraView(
    modifier: Modifier = Modifier,
    bitmap: ImageBitmap? = null,
    uri: Uri? = null,
    message: String = "",
    onSubmit: () -> Unit = { },
    onMessageChange: (String) -> Unit = {},
    onDismiss: () -> Unit = { },
    onRequestPermissionResult: (Boolean) -> Unit = { },
    onCameraImageResult: (Boolean) -> Unit = { },
) {
    val colorScheme = LocalColorScheme.current
    val requestPermissionLauncher = rememberRequestPermissionLauncher(onRequestPermissionResult)

    val cameraLauncher = rememberCameraLauncher(onCameraImageResult)

    LaunchedEffect(Unit) {
        requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
    }

    LaunchedEffect(uri) {
        uri.let {
            it ?: return@LaunchedEffect
            cameraLauncher.launch(it)
        }
    }

    Box(modifier = modifier) {
        Column(
            modifier
                .padding(horizontal = 16.dp, vertical = 0.dp)
                .clip(shape = ShapeDefaults.Large),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (bitmap != null) {
                Image(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    bitmap = bitmap,
                    contentDescription = null
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(color = colorScheme.surfaceContainerLow)
                ) {}
            }
            ChatInputTextField(
                value = message,
                onValueChange = onMessageChange,
                trailingActions = {
                    IconButton(onClick = onSubmit) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null
                        )
                    }
                },
                onDone = onSubmit
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Box(modifier = Modifier.fillMaxSize()) {
        CameraView()
    }
}
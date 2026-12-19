package dev.timray.messager.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil3.request.ImageRequest
import coil3.request.crossfade


@Composable
fun rememberImageModel(src: String): ImageRequest {
    val context = LocalContext.current

    return remember(src) {
        ImageRequest.Builder(context)
            .data(src)
            .crossfade(true)
            .build()
    }
}

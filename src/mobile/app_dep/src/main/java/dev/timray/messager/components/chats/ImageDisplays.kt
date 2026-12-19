package dev.timray.messager.components.chats

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.timray.messager.components.common.rememberImageModel
import dev.timray.messager.core.PhotoInfo

@Composable
fun ImageDisplay(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Image(
            modifier = Modifier.clip(shape = MaterialTheme.shapes.medium),
            bitmap = bitmap, contentDescription = null
        )
    }
}

@Composable
fun InsetImagesDisplay(bitmaps: List<ImageBitmap>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        bitmaps.forEach {
            ImageDisplay(
                modifier = Modifier.weight(1f),
                bitmap = it
            )
        }
    }
}

@Composable
fun MessageImageDisplay(
    models: List<PhotoInfo>,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Row {
            models.forEach {
                AsyncImage(
                    modifier = Modifier.clip(shape = MaterialTheme.shapes.medium),
                    model = rememberImageModel(it.src),
                    contentDescription = it.altText,
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}
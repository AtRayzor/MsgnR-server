package dev.timray.messager.screens.chats.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

val LocalScaffoldPaddingValues =
    compositionLocalOf<PaddingValues> {
        error("No scaffold padding values were provided in this context.")
    }

@Composable
fun ChatScreensLayout(
    topBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Box {
            topBar()
        }
        Box {
            content()
        }
    }
}

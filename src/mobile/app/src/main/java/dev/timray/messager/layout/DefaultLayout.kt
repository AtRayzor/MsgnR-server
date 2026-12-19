package dev.timray.messager.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DefaultLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Scaffold { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            Box(modifier = modifier) {
                content()
            }
        }
    }
}

package dev.timray.messager.layout

import android.icu.text.CaseMap
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun AppFullScreenModal(
    content: @Composable () -> Unit = { },
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = false,
            usePlatformDefaultWidth = false,
        )
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalContentLayout(
    title: @Composable () -> Unit,
    onBackArrowClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = { },
    content: @Composable () -> Unit,
) {
    Scaffold(topBar = {
        TopAppBar(
            title = title,
            navigationIcon = {
                IconButton(onClick = onBackArrowClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "back arrow"
                    )
                }
            },
            actions = actions
        )
    }) { paddingValues ->
        Surface(
            modifier = Modifier.padding(paddingValues),
        ) {
            content()
        }
    }
}


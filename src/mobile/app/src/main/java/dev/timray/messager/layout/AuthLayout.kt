package dev.timray.messager.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.timray.messager.components.alerts.AlertDialog
import dev.timray.messager.components.alerts.ErrorAlertState
import dev.timray.messager.ui.theme.LocalTheme

@Composable
fun AuthLayout(
    errorState: ErrorAlertState? = null,
    onErrorDismissed: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Scaffold { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier =
                    Modifier
                        .padding(paddingValues)
                        .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .sizeIn(maxWidth = 600.dp)
                            .fillMaxWidth()
                            .padding(16.dp),
                ) {
                    content()
                }
            }
        }
    }
    if (onErrorDismissed != null) {
        AlertDialog(
            onDismiss = onErrorDismissed,
            state = errorState,
        )
    }
}

@Composable
fun AuthContentLayout(
    title: String,
    subtitle: String? = null,
    actions: @Composable (ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalTheme.current

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    subtitle,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = theme.colorScheme.onSurfaceVariant,
                        ),
                )
            }
        }
        Column(
            modifier =
                Modifier.verticalScroll(state = rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }

            if (actions != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    actions()
                }
            }
        }
    }
}

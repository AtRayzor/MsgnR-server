package dev.timray.messager.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.timray.messager.app.LocalNavigator
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.CommonNavEntryGroup
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.utils.NotificationSeverity

fun NavDestinationEntryProviderScope<CommonNavEntryGroup, CommonNavDestinationKey.Notification>.content() {
    layout { content ->
        val theme = LocalTheme.current

        Box(
            modifier = Modifier
                .clip(shape = theme.shapes.medium)
                .background(color = theme.colorScheme.surface)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 40.dp)
        ) {
            content()
        }
    }

    entry {
        val navigator = LocalNavigator.currentOrThrow
        val theme = LocalTheme.current

        val icon = key.icon
            ?: when (key.severity) {
                NotificationSeverity.ERROR -> Icons.Outlined.Error
                NotificationSeverity.INFO -> Icons.Outlined.Info
                NotificationSeverity.SUCCESS -> Icons.Outlined.CheckCircle
                NotificationSeverity.WARNING -> Icons.Outlined.Warning
            }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NotificationHeader(
                    headline = key.headline,
                    icon = icon,
                    severity = key.severity
                )

                key.supportingText.let {
                    if (it != null) {
                        Box {
                            Text(text = it, style = theme.typography.bodyMedium)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { navigator.navigate { updateStack { it.dropLast() } } }) {
                    Text(key.buttonText)
                }
            }
        }

    }
}

@Composable
private fun NotificationHeader(
    headline: String,
    icon: ImageVector,
    severity: NotificationSeverity
) {
    val theme = LocalTheme.current
    val (bgColor, fgColor) = when (severity) {
        NotificationSeverity.ERROR ->
            theme.colorScheme.errorContainer to theme.colorScheme.error

        NotificationSeverity.INFO ->
            theme.colorScheme.infoContainer to theme.colorScheme.onInfoContainer

        NotificationSeverity.SUCCESS ->
            theme.colorScheme.success to theme.colorScheme.onSuccessContainer

        NotificationSeverity.WARNING ->
            theme.colorScheme.warningContainer to theme.colorScheme.onWarningContainer
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .clip(shape = CircleShape)
                .size(48.dp)
                .background(color = bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.size(36.dp),
                imageVector = icon,
                contentDescription = null,
                tint = fgColor
            )
        }

        Box {
            Text(
                text = headline,
                style = theme.typography.headlineMedium.copy(
                    color = fgColor,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            )
        }
    }
}
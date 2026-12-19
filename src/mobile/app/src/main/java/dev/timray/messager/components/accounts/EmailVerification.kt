package dev.timray.messager.components.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography
import dev.timray.messager.ui.theme.MessageRTheme

@Composable
fun EmailVerification(
    emailAddress: String,
    onResendRequested: () -> Unit = { },
) {
    val typography = LocalTypography.current
    val colorScheme = LocalColorScheme.current

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Check your email",
                style = typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                modifier = Modifier.sizeIn(maxWidth = 400.dp),
                text = "A message has been sent to $emailAddress.  " +
                        "Please open the email and click the provided verify button.",
                style =
                    typography.bodyLarge.copy(color = colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
        }
        FilledTonalButton(onClick = onResendRequested) {
            Text("Resend email")
        }
    }

}


@Preview
@Composable
private fun Preview() {
    MessageRTheme() {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmailVerification("jack@example.com")
        }
    }
}
package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.model.auth.PasswordValidationState
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme

@Composable
fun PasswordValidationIcon(isValid: Boolean) {
    val theme = LocalTheme.current
    val iconColor =
        if (isValid)
            theme.colorScheme.success
        else theme.colorScheme.error
    val iconImageVector =
        if (isValid)
            Icons.Outlined.CheckCircle
        else Icons.Outlined.Cancel
    val contentDescription = if (isValid) "check in circle" else "x in circle"
    Icon(
        modifier = Modifier.size(16.dp),
        imageVector = iconImageVector,
        contentDescription = contentDescription,
        tint = iconColor
    )
}

@Composable
fun PasswordValidationItem(text: String, isValid: Boolean) {
    val theme = LocalTheme.current
    val typography = theme.typography
    val textColor =
        if (isValid)
            theme.colorScheme.success
        else theme.colorScheme.error

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PasswordValidationIcon(isValid)
        Text(text, style = typography.labelMedium.copy(color = textColor))
    }
}

@Composable
fun PasswordValidationDisplay(validationState: PasswordValidationState) {
    if(validationState is PasswordValidationState.Content) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PasswordValidationItem(
                text = "has at least one uppercase character",
                isValid = validationState.hasUppercase,
            )
            PasswordValidationItem(
                text = "has at least one lowercase character",
                isValid = validationState.hasLowerCase,
            )

            PasswordValidationItem(
                text = "has at least one digit",
                isValid = validationState.hasDigit,
            )
            PasswordValidationItem(
                text = "has at least one special character",
                isValid = validationState.hasSpecialChar,
            )
            PasswordValidationItem(
                text = "is 8 - 25 characters in length",
                isValid = validationState.hasValidLength,
            )
            PasswordValidationItem(
                text = "has no invalid characters",
                isValid = validationState.hasNoInvalidChars,
            )
            PasswordValidationItem(
                text = "the passwords match",
                isValid = validationState.passwordsMatch,
            )
        }
    }
}

@Preview
@Composable
fun Preview() {
    val backgroundColor = LocalColorScheme.current.background
    MessageRTheme() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            PasswordValidationDisplay(
                PasswordValidationState.Content(hasUppercase = true, hasDigit = true)
            )
        }
    }
}

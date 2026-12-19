package dev.timray.messager.components.accounts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun PasswordTextField(
    label: String? = null,
    value: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    onChange: (String) -> Unit = { },
    onDone: KeyboardActionScope.() -> Unit = { },
    enableDoneAction: Boolean = false,
) {
    var selection by remember { mutableStateOf(TextRange(0)) }
    var showPassword by remember { mutableStateOf(false) }
    val imeAction = if (enableDoneAction) ImeAction.Done else ImeAction.None
    val visibilityIcon =
        if (!showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
    val visualTransformation =
        if (!showPassword) PasswordVisualTransformation() else VisualTransformation.None


    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = TextFieldValue(value ?: "", selection = selection),
        label = { Text(label ?: "") },
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions.Default.copy(
            capitalization = KeyboardCapitalization.None,
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
            showKeyboardOnFocus = true,
        ),
        isError = isError,
        onValueChange = { value ->
            selection = value.selection
            onChange(value.text)
        },
        supportingText = {
            if (isError) {
                Text(errorText ?: "")
            }
        },
        keyboardActions = KeyboardActions(
            onDone = onDone,
        ),
        trailingIcon = {
            Icon(
                modifier = Modifier.clickable(
                    enabled = true,
                    onClick = { showPassword = !showPassword }),
                imageVector = visibilityIcon,
                contentDescription = "password visibility",
            )
        }
    )
}

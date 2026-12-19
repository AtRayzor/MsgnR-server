package dev.timray.messager.components.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val phonNumberRegex = Regex("^\\d{0,10}")

@Composable
fun PhoneNumberTextField(
    modifier: Modifier = Modifier,
    label: String? = null,
    value: String? = null,
    onChange: (String) -> Unit = { },
    onDone: KeyboardActionScope.() -> Unit = { },
    onNext: KeyboardActionScope.() -> Unit = { },
    isError: Boolean = false,
    errorText: String? = null,
) {
    var selection by remember { mutableStateOf(TextRange(0)) }
    var currentText by remember { mutableStateOf("") }

    OutlinedTextField(
        modifier = modifier,
        value = TextFieldValue(value ?: "", selection),
        label = { Text(label ?: "") },
        onValueChange = {
            selection = if (currentText != it.text) TextRange(it.text.length) else selection
            currentText = if (phonNumberRegex.matches(it.text)) it.text else currentText
            onChange(currentText)
        },
        isError = isError,
        visualTransformation = PhoneNumberVisualTransformation(),
        supportingText = {
            if (isError && !errorText.isNullOrEmpty()) {
                Text(errorText)
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Phone,
            autoCorrectEnabled = false,
            showKeyboardOnFocus = true
        ),
        keyboardActions = KeyboardActions(onDone = onDone, onNext = onNext)
    )
}

@Preview
@Composable
private fun Preview() {
    var phoneNumber by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        PhoneNumberTextField(
            label = "Phone number",
            value = phoneNumber,
            onChange = {
                phoneNumber = it
            },
        )
    }
}
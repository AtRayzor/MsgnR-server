package dev.timray.messager.components.accounts

import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

val regex = Regex("^[A-Za-z]*$")

@Composable
fun NameTextField(
    modifier: Modifier = Modifier,
    value: String,
    label: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    onChange: (String) -> Unit = { },
    onDone: KeyboardActionScope.() -> Unit = { },
    onNext: KeyboardActionScope.() -> Unit = { }

) {

    var selection by remember { mutableStateOf(TextRange(0)) }
    OutlinedTextField(
        modifier = modifier,
        value = TextFieldValue(text = value, selection = selection),
        label = { if (label != null) Text(label) },
        singleLine = true,
        isError = isError,
        onValueChange = {
            val text = if (regex.matches(it.text)) it.text else return@OutlinedTextField
            selection =
                if (it.selection.start == it.selection.end && it.selection.end == it.text.length && text.length < it.text.length)
                    TextRange(text.length) else it.selection

            onChange(text)
        },

        supportingText = {
            if (isError) {
                Text(errorText ?: "")
            }
        },
        keyboardActions = KeyboardActions(
            onDone = onDone,
            onNext = onNext
        )
    )
}
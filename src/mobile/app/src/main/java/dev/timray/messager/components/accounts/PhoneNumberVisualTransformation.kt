package dev.timray.messager.components.accounts

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import kotlin.math.min

class PhoneNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(
            text = transformText(text),
            offsetMapping = PhoneNumberOffsetMapping()
        )

    private fun transformText(text: AnnotatedString): AnnotatedString {
        val areaCode = if (text.isNotEmpty()) text.substring(0..min(text.length - 1, 2)) else null
        val extension = if (text.length > 3) text.substring(3..min(text.length - 1, 5)) else null
        val num = if (text.length > 6) text.substring(6..min(text.length - 1, 9)) else null

        val builder = StringBuilder()

        if (!areaCode.isNullOrEmpty()) {
            builder.append('(')
            builder.append(areaCode)
        }

        if (!extension.isNullOrEmpty()) {
            builder.append(") ")
            builder.append(extension)
        }

        if (!num.isNullOrEmpty()) {
            builder.append('-')
            builder.append(num)
        }

        return AnnotatedString(builder.toString())
    }
}

class PhoneNumberOffsetMapping : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int =
        when (offset) {
            0 -> offset
            in 1..3 -> offset + 1
            in 4..6 -> offset + 3
            else -> offset + 4
        }

    override fun transformedToOriginal(offset: Int): Int =
        when (offset) {
            0 -> offset
            in 1..5 -> offset - 1
            in 6..10 -> offset - 3
            else -> offset - 4
        }
}
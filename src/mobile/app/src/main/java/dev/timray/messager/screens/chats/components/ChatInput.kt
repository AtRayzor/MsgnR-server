package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ShapeDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalTheme
import dev.timray.messager.ui.theme.MessageRTheme

private data class ChatInputTextFieldColors(
    val surface: Color,
    val content: Color,
    val cursor: Color,
)

@Composable
fun ChatInputTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle = TextStyle.Default,
    maxLines: Int = 10,
    onDone: (() -> Unit)? = null,
    upperInsetContent: (@Composable () -> Unit)? = null,
    leadingActions: (@Composable RowScope.() -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
) {
    val theme = LocalTheme.current
    val colors =
        if (!theme.isDarkTheme) {
            ChatInputTextFieldColors(
                surface = theme.palettes.secondary.l95,
                content = theme.colorScheme.onSecondaryFixedVariant,
                cursor = theme.colorScheme.outline,
            )
        } else {
            ChatInputTextFieldColors(
                surface = theme.colorScheme.surfaceContainerHighest,
                content = theme.colorScheme.onSecondaryFixed,
                cursor = theme.colorScheme.outline,
            )
        }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = false,
        minLines = 1,
        maxLines = maxLines,
        textStyle = textStyle.copy(color = colors.content),
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        keyboardOptions =
            KeyboardOptions
                .Default
                .copy(
                    capitalization = KeyboardCapitalization.Sentences,
                    autoCorrectEnabled = true,
                    imeAction = ImeAction.Done,
                    showKeyboardOnFocus = true,
                ),
        keyboardActions =
            KeyboardActions(
                onDone = {
                    if (onDone != null) {
                        onDone()
                    }
                },
            ),
        cursorBrush = SolidColor(colors.cursor),
        decorationBox =
            { inner ->
                CompositionLocalProvider(
                    LocalContentColor provides colors.content,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .sizeIn(minHeight = 32.dp, maxWidth = 520.dp)
                                .fillMaxWidth()
                                .clip(
                                    ShapeDefaults.ExtraLarge,
                                ).background(color = colors.surface)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (upperInsetContent != null) {
                            Box { upperInsetContent() }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                modifier
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (leadingActions != null) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        leadingActions()
                                    }
                                }
                                Box(modifier = Modifier.weight(weight = 1f)) { inner() }
                                if (trailingActions != null) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        trailingActions()
                                    }
                                }
                            }
                        }
                    }
                }
            },
    )
}

@Preview
@Composable
private fun Preview() {
    var value by remember { mutableStateOf("") }

    MessageRTheme {
        val theme = LocalTheme.current

        Box(
            modifier =
                Modifier
                    .background(color = theme.colorScheme.background)
                    .fillMaxSize(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                ChatInputTextField(
                    value = value,
                    onValueChange = { value = it },
                    leadingActions = {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector = Icons.Outlined.EmojiEmotions,
                            contentDescription = "image input",
                        )
                    },
                    trailingActions = {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            imageVector = Icons.Outlined.Image,
                            contentDescription = "image input",
                        )
                    },
                )
            }
        }
    }
}

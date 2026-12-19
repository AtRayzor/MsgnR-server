package dev.timray.messager.screens.chats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

@Composable
fun AppSearchBar(
    query: String,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit = { },
    placeHolder: String = "Search",
    enabled: Boolean = true,
) {
    val colorScheme = LocalColorScheme.current
    val typography = LocalTypography.current
    val imeAction = if (query.isNotEmpty()) ImeAction.Search else ImeAction.None

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        enabled = enabled,
        keyboardOptions =
            KeyboardOptions.Default.copy(
                showKeyboardOnFocus = true,
                keyboardType = KeyboardType.Text,
                imeAction = imeAction,
            ),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { inner ->

            Box(modifier = modifier) {
                Row(
                    modifier =
                        Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(color = colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    placeHolder,
                                    style = typography.bodyLarge.copy(color = colorScheme.onSurfaceVariant),
                                )
                            }

                            inner()
                        }
                    }
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
    )
}

@Preview
@Composable
private fun Preview() {
    AppSearchBar(query = "", onQueryChange = { })
}

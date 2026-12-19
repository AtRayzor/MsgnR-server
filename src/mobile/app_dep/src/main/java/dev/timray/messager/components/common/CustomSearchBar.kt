package dev.timray.messager.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.MessageRTheme

@Composable
fun SearchBar(
    query: String,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit = { },
    leadingActions: (@Composable RowScope.() -> Unit)? = null,
    trailingActions: (@Composable RowScope.() -> Unit)? = null,
) {
    val colorScheme = LocalColorScheme.current
    val startPadding =
        if (leadingActions == null) 16.dp else 12.dp
    val endPadding =
        if (trailingActions == null) 16.dp else 12.dp

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .clip(shape = RoundedCornerShape(50))
                    .defaultMinSize(minHeight = 36.dp)
                    .background(color = colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = modifier) {
                    Row(
                        modifier = Modifier.padding(start = startPadding, end = endPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SideContent { leadingActions?.invoke(this) }
                        Row(modifier = Modifier.weight(1f)) { inner() }
                        SideContent { trailingActions?.invoke(this) }
                    }
                }
            }
        }
    )
}

@Composable
private fun SideContent(content: @Composable RowScope.() -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides LocalColorScheme.current.onSurfaceVariant
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Preview
@Composable
fun Prev() {
    MessageRTheme {
        SearchBar(
            modifier = Modifier.fillMaxWidth(),
            query = "",
            leadingActions = { },
            trailingActions = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null
                )
            }

        )
    }
}